package dev.catbit.mosaic.client.test.support

import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventTriggerDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicRuntimeObserver
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.MosaicScreenStateHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenExtrasHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.manager.TilesManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.internal.screen.ScreenTileSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

/**
 * A screen `"home"` of the root navigator, built by the client's real Koin graph the way
 * `MosaicScreen` builds it, with [initialTiles] and [failureTiles], opened with [data]. [observer] is
 * bound as the `MosaicRuntimeObserver` when given; [additionalModule] and [eventDefinitions] extend
 * the graph. Its `stateHolderScope` runs on `Dispatchers.Main`, which the test sets.
 */
class TestScreen(
    observer: MosaicRuntimeObserver? = null,
    initialTiles: List<TileSchema> = listOf(checkbox("initial")),
    failureTiles: List<TileSchema> = listOf(checkbox("failed")),
    data: Map<String, Any>? = null,
    eventDefinitions: List<EventDefinition<out EventSchema>> = emptyList(),
    tileDefinitions: List<TileDefinition<out TileSchema>> = emptyList(),
    eventTriggerDefinitions: List<EventTriggerDefinition<out EventTrigger>> = emptyList(),
    additionalModule: Module = module { },
    applicationId: String = "test"
) {
    val application = mosaicTestKoin(
        applicationId = applicationId,
        additionalModule = module {
            if (observer != null) single<MosaicRuntimeObserver> { observer }
            includes(additionalModule)
        },
        eventDefinitions = eventDefinitions,
        tileDefinitions = tileDefinitions,
        eventTriggerDefinitions = eventTriggerDefinitions
    )

    val koin = application.koin

    val logger = koin.get<MosaicLogger>() as RecordingLogger

    val holder: MosaicScreenStateHolder = run {
        koin.get<ScreenExtrasHolder>().forNavigator(NavigatorsHolder.ROOT_NAVIGATOR_ID).registerExtra(
            screenId = "home",
            initialTiles = initialTiles.toPersistentList(),
            initialEvents = persistentListOf(),
            failureTiles = failureTiles.toPersistentList(),
            failureEvents = persistentListOf()
        )
        koin.get<MosaicScreenStateHolder> {
            parametersOf(NavigatorsHolder.ROOT_NAVIGATOR_ID, "home", ScreenNavKey.NavigationData(data), null as TilesManager?)
        }
    }

    /** The screen's current root tile. */
    val root get() = holder.uiState.value.rootTile as ScreenTileSchema

    /** The tile [id] anywhere under the root, looking inside columns. */
    fun find(id: String, tiles: List<TileSchema> = root.tiles): TileSchema? = tiles.firstNotNullOfOrNull {
        if (it.id == id) it else (it as? ColumnTileSchema)?.let { column -> find(id, column.tiles) }
    }

    /** The ids of the children of the column [id]. */
    fun childIds(id: String) = (find(id) as ColumnTileSchema).tiles.map { it.id }
}
