package dev.catbit.mosaic.client.ui.sdui.foundation.data_processor

import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.addTilesEvent
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.column
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.Event
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.extensions.toAny
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.serialization.PolymorphicSerializer
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException

@OptIn(ExperimentalCoroutinesApi::class)
class EventRunnerDataProcessorTest {

    private val results = mutableListOf<Result<Unit>>()
    private var input: Any = Unit

    private val screen by lazy {
        TestScreen(
            initialTiles = listOf(column("group")),
            eventDefinitions = listOf(
                scriptedEvents { event ->
                    if (event.id != "process") return@scriptedEvents
                    val processor = getAll<DataProcessor>().single { it.id == "EVENT_RUNNER" }
                    results += with(processor) { process(input) }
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

    private fun EventSchema.asData() =
        screen.koin.get<MosaicSerializer>().json.encodeToJsonElement(PolymorphicSerializer(EventSchema::class), this).toAny()!!

    private fun process(data: () -> Any) {
        input = data()
        screen.holder.onEvent(Event.OnUIEvent(UIEvent.EventSchemaHolderUIEvent(listOf(ScriptedEvent("process")), null)))
    }

    @Test
    fun oneSerializedEventRuns() = testCase {
        whenever { process { addTilesEvent("add", "group", checkbox("a")).asData() } }

        then {
            assertTrue(results.single().isSuccess)
            assertEquals(listOf("a"), screen.childIds("group"))
        }
    }

    @Test
    fun everyEventOfAListRunsInOrderAndOtherEntriesAreSkipped() = testCase {
        whenever {
            process {
                listOf(
                    addTilesEvent("first", "group", checkbox("a")).asData(),
                    "not an event",
                    addTilesEvent("second", "group", checkbox("b")).asData()
                )
            }
        }

        then {
            assertTrue(results.single().isSuccess)
            assertEquals(listOf("a", "b"), screen.childIds("group"))
        }
    }

    @Test
    fun aValueThatIsNotAnObjectOrAListDoesNothing() = testCase {
        whenever { process { "just text" } }

        then {
            assertTrue(results.single().isSuccess)
            assertEquals(emptyList(), screen.childIds("group"))
        }
    }

    @Test
    fun anObjectThatIsNotAnEventFails() = testCase {
        whenever { process { mapOf("type" to "NoSuchEvent", "id" to "x") } }

        then {
            assertIs<SerializationException>(results.single().exceptionOrNull())
            assertEquals(emptyList(), screen.childIds("group"))
        }
    }
}
