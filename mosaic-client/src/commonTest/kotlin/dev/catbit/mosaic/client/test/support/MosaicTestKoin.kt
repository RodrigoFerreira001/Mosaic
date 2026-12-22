package dev.catbit.mosaic.client.test.support

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import dev.catbit.mosaic.client.di.MosaicModules
import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.client.application.MosaicColorScheme
import kotlinx.serialization.modules.SerializersModule
import org.koin.core.KoinApplication
import org.koin.core.module.Module
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * A [MosaicLogger] that keeps every message it is given, so a test can read what the framework
 * logged.
 */
class RecordingLogger : MosaicLogger(Level.DEBUG) {
    val messages = mutableListOf<Pair<Level, String>>()

    override fun display(level: Level, msg: String) {
        messages += level to msg
    }

    val errors get() = messages.filter { it.first == Level.ERROR }.map { it.second }
}

/**
 * The client's real Koin graph, as `MosaicApplication` builds it, with the built-in tiles and events
 * plus [eventDefinitions], a fake base URL and the given [logger]. [additionalModule] can override
 * any binding.
 */
fun mosaicTestKoin(
    logger: MosaicLogger = RecordingLogger(),
    additionalModule: Module = module { },
    eventDefinitions: List<EventDefinition<out EventSchema>> = emptyList()
): KoinApplication = koinApplication {
    modules(
        MosaicModules(
            applicationId = "test",
            baseUrl = "http://localhost",
            additionalModule = additionalModule,
            logger = logger,
            colorScheme = MosaicColorScheme(lightColorScheme(), darkColorScheme()),
            tileDefinitions = emptyList(),
            eventDefinitions = eventDefinitions,
            eventTriggerDefinitions = emptyList(),
            drawableResources = emptyMap(),
            additionalSerializersModule = SerializersModule { },
        ).modules
    )
}
