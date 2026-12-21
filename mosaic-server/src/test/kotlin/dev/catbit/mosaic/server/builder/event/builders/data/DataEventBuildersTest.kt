package dev.catbit.mosaic.server.builder.event.builders.data

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.data.AccessModeSchema
import dev.catbit.mosaic.core.data.schemas.event.data.DataSourceSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.CheckForReceivedDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.GetDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.ProcessDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.RemoveDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.SendDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.TransformDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.data.UpdateDataEventSchema.Update.UpdateDate
import dev.catbit.mosaic.core.data.schemas.event.events.event.TriggerEventEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.data.fullAccessMode
import dev.catbit.mosaic.server.builder.data.plainDataBase
import dev.catbit.mosaic.server.builder.data.screenPlainData
import dev.catbit.mosaic.server.builder.data.singleAccessMode
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.event.TriggerEvent
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DataEventBuildersTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build()

    private val child = TriggerEventEventSchema(id = "next", trigger = EventTriggers.onSuccess(), events = persistentListOf(), eventId = "save")

    private val children: EventSchemaBuilderScope.() -> Unit = {
        TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
    }

    @Test
    fun checkForReceivedDataCarriesEveryParameter() {
        assertEquals(
            listOf<EventSchema>(
                CheckForReceivedDataEventSchema(id = "check", trigger = EventTriggers.onDisplay(), events = persistentListOf(child), dataKey = "cart")
            ),
            build { CheckForReceivedData(id = "check", trigger = EventTriggers.onDisplay(), events = children, dataKey = "cart") }
        )
    }

    @Test
    fun processDataCarriesEveryParameter() {
        assertEquals(
            listOf<EventSchema>(
                ProcessDataEventSchema(id = "process", trigger = EventTriggers.onClick(), events = persistentListOf(child), processWith = "totals")
            ),
            build { ProcessData(id = "process", trigger = EventTriggers.onClick(), events = children, processWith = "totals") }
        )
    }

    @Test
    fun sendDataCarriesEveryParameterAndSendsNoDataByDefault() {
        assertEquals(
            listOf<EventSchema>(
                SendDataEventSchema(id = "send", trigger = EventTriggers.onClick(), events = persistentListOf(child), dataKey = "cart", data = mapOf("total" to 3)),
                SendDataEventSchema(id = "empty", trigger = EventTriggers.onClick(), events = persistentListOf(), dataKey = "cart", data = null)
            ),
            build {
                SendData(id = "send", trigger = EventTriggers.onClick(), events = children, dataKey = "cart", data = mapOf("total" to 3))
                SendData(id = "empty", trigger = EventTriggers.onClick(), dataKey = "cart")
            }
        )
    }

    @Test
    fun getDataKeepsEveryReadingInOrder() {
        assertEquals(
            listOf<EventSchema>(
                GetDataEventSchema(
                    id = "get",
                    trigger = EventTriggers.onDisplay(),
                    events = persistentListOf(child),
                    readings = persistentListOf(
                        GetDataEventSchema.Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Single("token")),
                        GetDataEventSchema.Reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)
                    )
                )
            ),
            build {
                GetData(id = "get", trigger = EventTriggers.onDisplay(), events = children) {
                    reading(plainDataBase(), singleAccessMode("token"))
                    reading(screenPlainData(), fullAccessMode())
                }
            }
        )
    }

    @Test
    fun removeDataKeepsEveryDeletionInOrder() {
        assertEquals(
            listOf<EventSchema>(
                RemoveDataEventSchema(
                    id = "remove",
                    trigger = EventTriggers.onClick(),
                    events = persistentListOf(child),
                    deletions = persistentListOf(
                        RemoveDataEventSchema.Deletion(DataSourceSchema.PlainDataBase, AccessModeSchema.Single("token")),
                        RemoveDataEventSchema.Deletion(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)
                    )
                )
            ),
            build {
                RemoveData(id = "remove", trigger = EventTriggers.onClick(), events = children) {
                    addDeletion(plainDataBase(), singleAccessMode("token"))
                    addDeletion(screenPlainData(), fullAccessMode())
                }
            }
        )
    }

    @Test
    fun updateDataKeepsEveryUpdateInOrder() {
        assertEquals(
            listOf<EventSchema>(
                UpdateDataEventSchema(
                    id = "update",
                    trigger = EventTriggers.onClick(),
                    events = persistentListOf(child),
                    updates = persistentListOf(
                        UpdateDataEventSchema.Update(DataSourceSchema.PlainDataBase, UpdateDate.Incoming),
                        UpdateDataEventSchema.Update(DataSourceSchema.ScreenPlainData, UpdateDate.Inline(mapOf("a" to 1)))
                    )
                )
            ),
            build {
                UpdateData(id = "update", trigger = EventTriggers.onClick(), events = children) {
                    update(plainDataBase(), incomingUpdateData())
                    update(screenPlainData(), inlineUpdateData(mapOf("a" to 1)))
                }
            }
        )
    }

    @Test
    fun everyUpdateDataHelperBuildsItsValue() {
        listOf(
            incomingUpdateData() to UpdateDate.Incoming,
            inlineUpdateData(mapOf("a" to 1, "b" to null)) to UpdateDate.Inline(mapOf("a" to 1, "b" to null)),
            inlineUpdateData("a" to 1, "b" to null) to UpdateDate.Inline(mapOf("a" to 1, "b" to null)),
            explicitUpdateData("count", 2) to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Inline(2)),
            explicitIncomingUpdateData("count") to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Incoming),
            explicitNullUpdateData("count") to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Inline(null))
        ).forEach { (built, expected) -> assertEquals<UpdateDate>(expected, built) }
    }

    @Test
    fun transformDataCarriesALiteralTemplateAndAppliesItOnceByDefault() {
        assertEquals(
            listOf<EventSchema>(
                TransformDataEventSchema(id = "each", trigger = EventTriggers.onSuccess(), events = persistentListOf(child), template = mapOf("name" to "{name}"), applyPerItem = true),
                TransformDataEventSchema(id = "once", trigger = EventTriggers.onSuccess(), events = persistentListOf(), template = "{name}", applyPerItem = false)
            ),
            build {
                TransformData(id = "each", trigger = EventTriggers.onSuccess(), events = children, template = mapOf("name" to "{name}"), applyPerItem = true)
                TransformData(id = "once", trigger = EventTriggers.onSuccess(), template = "{name}")
            }
        )
    }

    @Test
    fun anEventTemplateWithOneEventBecomesThatEvent() {
        val event = build {
            TransformData(id = "one", trigger = EventTriggers.onSuccess(), events = children, eventTemplate = children, applyPerItem = true)
        }.single() as TransformDataEventSchema

        assertEquals(TransformDataEventSchema(id = "one", trigger = EventTriggers.onSuccess(), events = persistentListOf(child), template = child, applyPerItem = true), event)
    }

    @Test
    fun anEventTemplateWithSeveralEventsOrNoneStaysAList() {
        val several = build {
            TransformData(id = "several", trigger = EventTriggers.onSuccess(), eventTemplate = {
                TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
                TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
            })
        }.single() as TransformDataEventSchema
        val none = build { TransformData(id = "none", trigger = EventTriggers.onSuccess()) }.single() as TransformDataEventSchema

        assertEquals(listOf(child, child), several.template)
        assertEquals(emptyList<EventSchema>(), none.template)
        assertEquals(false, none.applyPerItem)
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() {
        val events = build {
            CheckForReceivedData(trigger = EventTriggers.onDisplay(), dataKey = "a")
            CheckForReceivedData(trigger = EventTriggers.onDisplay(), dataKey = "a")
            ProcessData(trigger = EventTriggers.onClick(), processWith = "totals")
            SendData(trigger = EventTriggers.onClick(), dataKey = "cart")
            GetData(trigger = EventTriggers.onDisplay()) { reading(plainDataBase(), fullAccessMode()) }
            RemoveData(trigger = EventTriggers.onClick()) { addDeletion(plainDataBase(), fullAccessMode()) }
            UpdateData(trigger = EventTriggers.onClick()) { update(plainDataBase(), incomingUpdateData()) }
            TransformData(trigger = EventTriggers.onSuccess(), template = "{name}")
            TransformData(trigger = EventTriggers.onSuccess(), eventTemplate = children)
            EvaluateData(trigger = EventTriggers.onClick(), expression = incomingData().isNull())
        }

        assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
        assertEquals(events.size, events.map { it.id }.toSet().size)
    }
}
