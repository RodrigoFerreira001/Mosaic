package dev.catbit.mosaic.client.test.support

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import dev.catbit.mosaic.client.application.MosaicColorScheme
import dev.catbit.mosaic.client.di.MosaicModules
import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventTriggerDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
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
 * plus [eventDefinitions], a fake base URL and the given [logger], plus what the platform's host app
 * would give it ([platformTestModule]). [additionalModule] can override any binding. The local
 * database is named after [applicationId], so a fresh id gives a test a database of its own.
 */
fun mosaicTestKoin(
    logger: MosaicLogger = RecordingLogger(),
    applicationId: String = "test",
    appVersion: String? = null,
    additionalModule: Module = module { },
    eventDefinitions: List<EventDefinition<out EventSchema>> = emptyList(),
    tileDefinitions: List<TileDefinition<out TileSchema>> = emptyList(),
    eventTriggerDefinitions: List<EventTriggerDefinition<out EventTrigger>> = emptyList()
): KoinApplication = koinApplication {
    modules(platformTestModule)
    modules(
        MosaicModules(
            applicationId = applicationId,
            appVersion = appVersion,
            baseUrl = "http://localhost",
            additionalModule = additionalModule,
            logger = logger,
            colorScheme = MosaicColorScheme(lightColorScheme(), darkColorScheme()),
            tileDefinitions = tileDefinitions,
            eventDefinitions = eventDefinitions,
            eventTriggerDefinitions = eventTriggerDefinitions,
            drawableResources = emptyMap(),
            additionalSerializersModule = SerializersModule { },
        ).modules
    )
}
