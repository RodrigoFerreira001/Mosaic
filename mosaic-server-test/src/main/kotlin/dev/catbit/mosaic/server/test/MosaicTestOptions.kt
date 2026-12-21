package dev.catbit.mosaic.server.test

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventTriggerDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.serialization.modules.SerializersModule
import org.jetbrains.compose.resources.DrawableResource
import org.koin.core.module.Module

/**
 * What the session's client is built with, beyond the device, network and resources: the same
 * extension points `mosaicDependencyInjectionConfig` offers an app, so a backend with custom tiles,
 * events or triggers tests them on the client that renders them.
 *
 * @property tileDefinitions custom tile definitions, merged with the built-in ones.
 * @property eventDefinitions custom event definitions, merged with the built-in ones.
 * @property eventTriggerDefinitions custom trigger definitions, merged with the built-in ones.
 * @property additionalSerializersModule extra serializers for custom field types.
 * @property additionalKoinModule extra Koin bindings a custom renderer or runner needs. It is loaded
 * before the session's own bindings (HTTP client, file system, database, permissions, camera,
 * observer), which always win.
 * @property drawableResources names an `Image` tile's `resourceName` resolves to, as in the app.
 * @property initialDeepLink link the app opens on start, as `MosaicNavigationConfig.initialDeepLink`.
 * @property idleTimeoutMillis real milliseconds [MosaicTestSession.waitForIdle] (and
 * [MosaicTestSession.start]) waits for the app to settle before failing, measured on the monotonic
 * clock, so a jump of the wall clock (waking from sleep, a clock adjustment) does not expire it.
 */
data class MosaicTestOptions(
    val tileDefinitions: List<TileDefinition<out TileSchema>> = emptyList(),
    val eventDefinitions: List<EventDefinition<out EventSchema>> = emptyList(),
    val eventTriggerDefinitions: List<EventTriggerDefinition<out EventTrigger>> = emptyList(),
    val additionalSerializersModule: SerializersModule = SerializersModule { },
    val additionalKoinModule: Module? = null,
    val drawableResources: Map<String, DrawableResource> = emptyMap(),
    val initialDeepLink: String? = null,
    val idleTimeoutMillis: Long = 15_000
)
