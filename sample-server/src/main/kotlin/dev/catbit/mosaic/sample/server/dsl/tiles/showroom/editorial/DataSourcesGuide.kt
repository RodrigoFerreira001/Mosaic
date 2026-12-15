package dev.catbit.mosaic.sample.server.dsl.tiles.showroom.editorial

import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.applicationPlainData
import dev.catbit.mosaic.server.builder.data.applicationSegmentedData
import dev.catbit.mosaic.server.builder.event.builders.data.inlineUpdateData
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.screenSegmentedData
import dev.catbit.mosaic.server.builder.data.segmentedDataBase
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.data.GetData
import dev.catbit.mosaic.server.builder.event.builders.data.RemoveData
import dev.catbit.mosaic.server.builder.event.builders.data.UpdateData
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal class DataSrc(val label: String, val dsl: String, val source: () -> DataSourceSchema)

internal const val GD_SEGMENT = "gd_prefs"

internal val persistentAndMemorySources = listOf(
    DataSrc("Application plain", "applicationPlainData()") { applicationPlainData() },
    DataSrc("Application segmented", "applicationSegmentedData(\"$GD_SEGMENT\")") { applicationSegmentedData(GD_SEGMENT) },
    DataSrc("Screen plain", "screenPlainData()") { screenPlainData() },
    DataSrc("Screen segmented", "screenSegmentedData(\"$GD_SEGMENT\")") { screenSegmentedData(GD_SEGMENT) },
    DataSrc("Database plain", "plainDataBase()") { plainDataBase() },
    DataSrc("Database segmented", "segmentedDataBase(\"$GD_SEGMENT\")") { segmentedDataBase(GD_SEGMENT) },
)

internal fun EventSchemaBuilderScope.writeSampleToAllSources(trigger: EventTrigger, events: EventSchemaBuilderScope.() -> Unit = {}) {
    UpdateData(
        trigger = trigger,
        events = events,
        updates = {
            persistentAndMemorySources.forEach { src ->
                update(src.source(), inlineUpdateData("gd_where" to src.label, "gd_city" to "Lisbon"))
            }
        }
    )
}

internal fun EventSchemaBuilderScope.removeSampleFromAllSources(trigger: EventTrigger, events: EventSchemaBuilderScope.() -> Unit = {}) {
    RemoveData(
        trigger = trigger,
        events = events,
        deletions = {
            persistentAndMemorySources.forEach { src ->
                val full = src.source() is DataSourceSchema.ApplicationSegmentedData ||
                    src.source() is DataSourceSchema.ScreenSegmentedData ||
                    src.source() is DataSourceSchema.SegmentedDataBase
                if (full) addDeletion(src.source(), AccessModeSchema.Full)
                else addDeletion(src.source(), AccessModeSchema.Batch(kotlinx.collections.immutable.persistentListOf("gd_where", "gd_city"), false, false))
            }
        }
    )
}

internal fun TileSchemaBuilderScope.gdWriteButton(prefix: String) {
    editButton("Write the sample") {
        writeSampleToAllSources(EventTriggers.onClick(), editOutcome(prefix, success = "Wrote gd_where and gd_city to the six sources", failure = "onFailure: a database write failed"))
    }
}

internal fun TileSchemaBuilderScope.gdResetButton(prefix: String, reset: String = "Nothing sent yet") {
    editButton("Remove the sample", tonal = false) {
        removeSampleFromAllSources(EventTriggers.onClick(), editOutcome(prefix, success = reset, failure = "onFailure: a database delete failed"))
    }
}

internal fun TileSchemaBuilderScope.gdReadButton(prefix: String, label: String, source: DataSourceSchema, access: AccessModeSchema) {
    editButton(label, tonal = false) {
        GetData(
            trigger = EventTriggers.onClick(),
            readings = { reading(source, access) },
            events = {
                setTextFromIncoming(EventTriggers.onSuccess(), "${prefix}_result", "$label: <||>")
                setTextFromIncoming(EventTriggers.onFailure(), "${prefix}_result", "$label failed: <||>")
            }
        )
    }
}

internal fun gdSingle(id: String) = singleAccessMode(id)
