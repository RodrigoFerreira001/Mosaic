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
import dev.catbit.mosaic.test.testCase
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
    fun checkForReceivedDataCarriesEveryParameter() = testCase {
        val result = whenever { build { CheckForReceivedData(id = "check", trigger = EventTriggers.onDisplay(), events = children, dataKey = "cart") } }

        then {
            assertEquals(listOf<EventSchema>(
                    CheckForReceivedDataEventSchema(id = "check", trigger = EventTriggers.onDisplay(), events = persistentListOf(child), dataKey = "cart")
                ), result)
        }
    }

    @Test
    fun processDataCarriesEveryParameter() = testCase {
        val result = whenever { build { ProcessData(id = "process", trigger = EventTriggers.onClick(), events = children, processWith = "totals") } }

        then {
            assertEquals(listOf<EventSchema>(
                    ProcessDataEventSchema(id = "process", trigger = EventTriggers.onClick(), events = persistentListOf(child), processWith = "totals")
                ), result)
        }
    }

    @Test
    fun sendDataCarriesEveryParameterAndSendsNoDataByDefault() = testCase {
        val result = whenever {
            build {
                    SendData(id = "send", trigger = EventTriggers.onClick(), events = children, dataKey = "cart", data = mapOf("total" to 3))
                    SendData(id = "empty", trigger = EventTriggers.onClick(), dataKey = "cart")
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    SendDataEventSchema(id = "send", trigger = EventTriggers.onClick(), events = persistentListOf(child), dataKey = "cart", data = mapOf("total" to 3)),
                    SendDataEventSchema(id = "empty", trigger = EventTriggers.onClick(), events = persistentListOf(), dataKey = "cart", data = null)
                ), result)
        }
    }

    @Test
    fun getDataKeepsEveryReadingInOrder() = testCase {
        val result = whenever {
            build {
                    GetData(id = "get", trigger = EventTriggers.onDisplay(), events = children) {
                        reading(plainDataBase(), singleAccessMode("token"))
                        reading(screenPlainData(), fullAccessMode())
                    }
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    GetDataEventSchema(
                        id = "get",
                        trigger = EventTriggers.onDisplay(),
                        events = persistentListOf(child),
                        readings = persistentListOf(
                            GetDataEventSchema.Reading(DataSourceSchema.PlainDataBase, AccessModeSchema.Single("token")),
                            GetDataEventSchema.Reading(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)
                        )
                    )
                ), result)
        }
    }

    @Test
    fun removeDataKeepsEveryDeletionInOrder() = testCase {
        val result = whenever {
            build {
                    RemoveData(id = "remove", trigger = EventTriggers.onClick(), events = children) {
                        addDeletion(plainDataBase(), singleAccessMode("token"))
                        addDeletion(screenPlainData(), fullAccessMode())
                    }
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    RemoveDataEventSchema(
                        id = "remove",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        deletions = persistentListOf(
                            RemoveDataEventSchema.Deletion(DataSourceSchema.PlainDataBase, AccessModeSchema.Single("token")),
                            RemoveDataEventSchema.Deletion(DataSourceSchema.ScreenPlainData, AccessModeSchema.Full)
                        )
                    )
                ), result)
        }
    }

    @Test
    fun updateDataKeepsEveryUpdateInOrder() = testCase {
        val result = whenever {
            build {
                    UpdateData(id = "update", trigger = EventTriggers.onClick(), events = children) {
                        update(plainDataBase(), incomingUpdateData())
                        update(screenPlainData(), inlineUpdateData(mapOf("a" to 1)))
                    }
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    UpdateDataEventSchema(
                        id = "update",
                        trigger = EventTriggers.onClick(),
                        events = persistentListOf(child),
                        updates = persistentListOf(
                            UpdateDataEventSchema.Update(DataSourceSchema.PlainDataBase, UpdateDate.Incoming),
                            UpdateDataEventSchema.Update(DataSourceSchema.ScreenPlainData, UpdateDate.Inline(mapOf("a" to 1)))
                        )
                    )
                ), result)
        }
    }

    @Test
    fun everyUpdateDataHelperBuildsItsValue() = testCase {
        val values = whenever {
            listOf<Pair<Any?, Any?>>(
                incomingUpdateData() to UpdateDate.Incoming,
                inlineUpdateData(mapOf("a" to 1, "b" to null)) to UpdateDate.Inline(mapOf("a" to 1, "b" to null)),
                inlineUpdateData("a" to 1, "b" to null) to UpdateDate.Inline(mapOf("a" to 1, "b" to null)),
                explicitUpdateData("count", 2) to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Inline(2)),
                explicitIncomingUpdateData("count") to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Incoming),
                explicitNullUpdateData("count") to UpdateDate.Explicit("count", UpdateDate.Explicit.ExplicitValue.Inline(null))
            )
        }

        then { values.forEach { (built, expected) -> assertEquals(expected, built) } }
    }

    @Test
    fun transformDataCarriesALiteralTemplateAndAppliesItOnceByDefault() = testCase {
        val result = whenever {
            build {
                    TransformData(id = "each", trigger = EventTriggers.onSuccess(), events = children, template = mapOf("name" to "{name}"), applyPerItem = true)
                    TransformData(id = "once", trigger = EventTriggers.onSuccess(), template = "{name}")
                }
        }

        then {
            assertEquals(listOf<EventSchema>(
                    TransformDataEventSchema(id = "each", trigger = EventTriggers.onSuccess(), events = persistentListOf(child), template = mapOf("name" to "{name}"), applyPerItem = true),
                    TransformDataEventSchema(id = "once", trigger = EventTriggers.onSuccess(), events = persistentListOf(), template = "{name}", applyPerItem = false)
                ), result)
        }
    }

    @Test
    fun anEventTemplateWithOneEventBecomesThatEvent() = testCase {
        val event = whenever {
            build {
                TransformData(id = "one", trigger = EventTriggers.onSuccess(), events = children, eventTemplate = children, applyPerItem = true)
            }.single() as TransformDataEventSchema
        }

        then {
            assertEquals(TransformDataEventSchema(id = "one", trigger = EventTriggers.onSuccess(), events = persistentListOf(child), template = child, applyPerItem = true), event)
        }
    }

    @Test
    fun anEventTemplateWithSeveralEventsOrNoneStaysAList() = testCase {
        val several = given {
            build {
                TransformData(id = "several", trigger = EventTriggers.onSuccess(), eventTemplate = {
                    TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
                    TriggerEvent(id = "next", trigger = EventTriggers.onSuccess(), eventId = "save")
                })
            }.single() as TransformDataEventSchema
        }

        val none = whenever { build { TransformData(id = "none", trigger = EventTriggers.onSuccess()) }.single() as TransformDataEventSchema }

        then {
            assertEquals(listOf(child, child), several.template)
            assertEquals(emptyList<EventSchema>(), none.template)
            assertEquals(false, none.applyPerItem)
        }
    }

    @Test
    fun withOnlyTheRequiredParametersEachEventGetsARandomIdAndNoChildren() = testCase {
        val events = whenever {
            build {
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
        }

        then {
            assertTrue(events.all { it.id.isNotBlank() && it.events == emptyList<EventSchema>() }, events.toString())
            assertEquals(events.size, events.map { it.id }.toSet().size)
        }
    }
}
