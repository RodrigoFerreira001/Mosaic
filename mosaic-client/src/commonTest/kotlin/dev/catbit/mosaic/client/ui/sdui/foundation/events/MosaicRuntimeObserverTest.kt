package dev.catbit.mosaic.client.ui.sdui.foundation.events

import dev.catbit.mosaic.client.test.support.ScriptedEvent
import dev.catbit.mosaic.client.test.support.TestScreen
import dev.catbit.mosaic.client.test.support.checkbox
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.scriptedEvents
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.Event
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class MosaicRuntimeObserverTest {

    @BeforeTest
    fun useATestMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun restoreTheMainDispatcher() = Dispatchers.resetMain()

    @Test
    fun anObserverThatOverridesNothingLeavesTheChainAsItIs() = testCase {
        val ran = given { mutableListOf<String>() }

        val screen = given {
            TestScreen(
                observer = object : MosaicRuntimeObserver {},
                initialTiles = listOf(checkbox("tile")),
                eventDefinitions = listOf(scriptedEvents { event ->
                    ran += event.id
                    onTrigger(EventTriggers.onSuccess())
                })
            )
        }

        whenever {
            screen.holder.onEvent(
                Event.OnUIEvent(
                    UIEvent.EventSchemaHolderUIEvent(
                        events = listOf(ScriptedEvent("first", EventTriggers.onClick(), listener("second", EventTriggers.onSuccess()))),
                        data = null,
                        originTileId = "tile",
                        trigger = EventTriggers.onClick()
                    )
                )
            )
        }

        then { assertEquals(listOf("first", "second"), ran) }
    }
}
