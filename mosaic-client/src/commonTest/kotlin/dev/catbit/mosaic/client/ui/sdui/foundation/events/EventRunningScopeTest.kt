package dev.catbit.mosaic.client.ui.sdui.foundation.events

import dev.catbit.mosaic.client.logger.Level
import dev.catbit.mosaic.client.logger.MosaicLogger
import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.Event
import dev.catbit.mosaic.client.ui.sdui.foundation.screen_tiles_broadcast.ScreenTilesBroadcastData
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class EventRunningScopeTest {

    private class TriggerObserver : MosaicRuntimeObserver {
        val fired = mutableListOf<String>()

        override fun onTriggerFired(screenId: String, eventId: String, trigger: EventTrigger) {
            fired += "$eventId ${trigger::class.simpleName}"
        }
    }

    private object Ping : ScreenTilesBroadcastData {
        override val tileId = "target"
    }

    private val ran = mutableListOf<String>()
    private val scripts = mutableMapOf<String, suspend EventRunningScope.(ScriptedEvent) -> Unit>()
    private val observer = TriggerObserver()

    private val screen by lazy {
        TestScreen(
            observer = observer,
            initialTiles = listOf(column("group")),
            eventDefinitions = listOf(
                scriptedEvents { event ->
                    ran += "${event.id} <- $incomingData"
                    scripts[event.id]?.invoke(this, event)
                }
            )
        )
    }

    @BeforeTest
    fun useATestMainDispatcher() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @AfterTest
    fun restoreTheMainDispatcher() {
        Dispatchers.resetMain()
    }

    private fun run(vararg events: EventSchema, data: Any? = null) =
        screen.holder.onEvent(Event.OnUIEvent(UIEvent.EventSchemaHolderUIEvent(events.toList(), data)))

    @Test
    fun aTriggerRunsOnlyTheChildrenListeningToItWithItsData() = testCase {
        given { scripts["parent"] = { onTrigger(EventTriggers.onSuccess(), data = "result") } }

        whenever {
            run(
                ScriptedEvent(
                    "parent",
                    EventTriggers.onClick(),
                    ScriptedEvent("onSuccess", EventTriggers.onSuccess()),
                    ScriptedEvent("onFailure", EventTriggers.onFailure()),
                    ScriptedEvent("onSuccessToo", EventTriggers.onSuccess())
                ),
                data = "click"
            )
        }

        then {
            assertEquals(listOf("parent <- click", "onSuccess <- result", "onSuccessToo <- result"), ran)
            assertEquals(listOf("parent OnSuccessEventTrigger"), observer.fired)
        }
    }

    @Test
    fun aTriggerOnAnEventWithNoChildrenIsStillReported() = testCase {
        given { scripts["leaf"] = { onTrigger(EventTriggers.onFailure()) } }

        whenever { run(ScriptedEvent("leaf")) }

        then {
            assertEquals(listOf("leaf <- null"), ran)
            assertEquals(listOf("leaf OnFailureEventTrigger"), observer.fired)
        }
    }

    @Test
    fun inlineEventsRunWithTheDataTheyAreGiven() = testCase {
        given {
            scripts["host"] = {
                runEventInline(ScriptedEvent("one"), data = 1)
                runEventInline(ScriptedEvent("bare"))
                runEventsInline(listOf(ScriptedEvent("two"), addTilesEvent("add", "group", checkbox("added"))), data = 2)
                runEventsInline(listOf(ScriptedEvent("none")))
            }
        }

        whenever { run(ScriptedEvent("host")) }

        then {
            assertEquals(listOf("host <- null", "one <- 1", "bare <- null", "two <- 2", "none <- null"), ran)
            assertEquals(listOf("added"), screen.childIds("group"))
        }
    }

    @Test
    fun broadcastDataReachesTheScreenChannel() = coroutineTestCase {
        val received = given { async(UnconfinedTestDispatcher(testScheduler)) { screen.holder.screenBroadcastChannel.channel.first() } }

        given { scripts["send"] = { broadcastData(Ping) } }

        whenever { run(ScriptedEvent("send")) }

        then { assertSame(Ping, received.await()) }
    }

    @Test
    fun dependenciesComeFromTheScreenScope() = testCase {
        var logger: MosaicLogger? = null

        var allLoggers: List<MosaicLogger> = emptyList()

        var present: MosaicLogger? = null

        var absent: ScreenTilesBroadcastData? = Ping

        var byClass: List<Any?> = emptyList()

        given {
            scripts["inject"] = {
                logger = get()
                allLoggers = getAll()
                present = getOrNull()
                absent = getOrNull()
                byClass = listOf(get(MosaicLogger::class), getOrNull(MosaicLogger::class), getOrNull(ScreenTilesBroadcastData::class))
            }
        }

        whenever { run(ScriptedEvent("inject")) }

        then {
            assertEquals(listOf(screen.logger, screen.logger, null), byClass)
            assertSame(screen.logger, logger)
            assertEquals(listOf<MosaicLogger>(screen.logger), allLoggers)
            assertSame(screen.logger, present)
            assertNull(absent)
        }
    }

    @Test
    fun incomingDataIsReadAsAMapOfAnythingOrOfStrings() = testCase {
        val read = given { mutableListOf<Any?>() }

        given {
            scripts["read"] = {
                read += incomingData.asMapAny()
                read += incomingData.asMapString()
            }
        }

        whenever {
            run(ScriptedEvent("read"), data = mapOf("name" to "Ana", "age" to 30))
            run(ScriptedEvent("read"), data = "not a map")
        }

        then {
            assertEquals<List<Any?>>(
                listOf(mapOf("name" to "Ana", "age" to 30), mapOf("name" to "Ana"), null, null),
                read
            )
        }
    }

    @Test
    fun logsGoToTheAppLogger() = testCase {
        given {
            scripts["log"] = {
                log(Level.INFO, "hello")
                logError(IllegalStateException("broken"), tag = "Custom")
            }
        }

        whenever { run(ScriptedEvent("log")) }

        then {
            assertTrue(Level.INFO to "hello" in screen.logger.messages, screen.logger.messages.toString())
            val error = screen.logger.errors.single()
            assertTrue(error.startsWith("Custom: ") && "broken" in error, error)
        }
    }
}
