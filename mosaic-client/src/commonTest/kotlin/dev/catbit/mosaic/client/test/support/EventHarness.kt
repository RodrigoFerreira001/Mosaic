package dev.catbit.mosaic.client.test.support

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.foundation.events.MosaicRuntimeObserver
import dev.catbit.mosaic.client.ui.sdui.foundation.events.UIEvent
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.Event
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema

/**
 * A real screen whose [ScriptedEvent]s record, in order, each run as its id and the incomingData it
 * received, then run the script registered for that id in [scripts]. [listener] builds the child
 * that shows which trigger an event under test fired and with what data; [fired] lists every trigger
 * the runtime reports, as `"<eventId> <trigger>"`, whether or not a child listens to it.
 */
class EventHarness(
    initialTiles: List<TileSchema> = listOf(column("group"))
) {
    val received = mutableListOf<Pair<String, Any?>>()
    val scripts = mutableMapOf<String, suspend EventRunningScope.(ScriptedEvent) -> Unit>()
    val fired = mutableListOf<String>()

    val screen = TestScreen(
        observer = object : MosaicRuntimeObserver {
            override fun onTriggerFired(screenId: String, eventId: String, trigger: EventTrigger) {
                fired += "$eventId ${trigger::class.simpleName?.removeSuffix("EventTrigger")}"
            }
        },
        initialTiles = initialTiles,
        eventDefinitions = listOf(
            scriptedEvents { event ->
                received += event.id to incomingData
                scripts[event.id]?.invoke(this, event)
            }
        )
    )

    val ran get() = received.map { it.first }

    fun dataOf(id: String) = received.single { it.first == id }.second

    fun run(vararg events: EventSchema, data: Any? = null) =
        screen.holder.onEvent(Event.OnUIEvent(UIEvent.EventSchemaHolderUIEvent(events.toList(), data)))
}

/** The [ScriptedEvent] that runs when its parent fires [trigger]. */
fun listener(id: String, trigger: EventTrigger) = ScriptedEvent(id, trigger)

/** Listeners for both outcomes, named `onSuccess` and `onFailure`. */
fun outcomes() = listOf(listener("onSuccess", EventTriggers.onSuccess()), listener("onFailure", EventTriggers.onFailure()))

/** Runs [block] on a fresh [EventHarness] over [initialTiles], in virtual time with an unconfined main dispatcher. */
@OptIn(ExperimentalCoroutinesApi::class)
fun eventTest(
    initialTiles: List<TileSchema> = listOf(column("group")),
    block: suspend TestScope.(EventHarness) -> Unit
) = runTest {
    Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
    try {
        block(EventHarness(initialTiles))
    } finally {
        Dispatchers.resetMain()
    }
}
