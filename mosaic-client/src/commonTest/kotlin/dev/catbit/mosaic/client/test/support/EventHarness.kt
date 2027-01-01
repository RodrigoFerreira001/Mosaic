package dev.catbit.mosaic.client.test.support

import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import org.koin.core.module.Module
import org.koin.dsl.module
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.file_system.StorageMigration
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.random.Random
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
import dev.catbit.mosaic.core.data.schemas.event.events.event.CancelEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.event.RunCancellableEventsEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase

/**
 * A real screen whose [ScriptedEvent]s record, in order, each run as its id and the incomingData it
 * received, then run the script registered for that id in [scripts]. [listener] builds the child
 * that shows which trigger an event under test fired and with what data; [fired] lists every trigger
 * the runtime reports, as `"<eventId> <trigger>"`, whether or not a child listens to it.
 */
class EventHarness(
    initialTiles: List<TileSchema> = listOf(column("group")),
    applicationId: String = "test",
    additionalModule: Module = module { },
    navigationData: Map<String, Any>? = null
) {
    val received = Recording<Pair<String, Any?>>()
    val scripts = mutableMapOf<String, suspend EventRunningScope.(ScriptedEvent) -> Unit>()
    val fired = Recording<String>()

    /** What the app's observer does when an event starts; what it throws comes out of the run of that event. */
    var onStart: (EventSchema) -> Unit = {}

    /** What the app's observer does when a tile fires a trigger, on the thread that fired it. */
    var onTileTriggered: (EventTrigger) -> Unit = {}
    private val finished = MutableStateFlow(emptyList<String>())

    val screen = TestScreen(
        observer = object : MosaicRuntimeObserver {
            override fun onTileTriggered(screenId: String, tileId: String, trigger: EventTrigger) = onTileTriggered(trigger)

            override fun onEventStarted(screenId: String, event: EventSchema) = onStart(event)

            override fun onTriggerFired(screenId: String, eventId: String, trigger: EventTrigger) {
                fired += "$eventId ${trigger::class.simpleName?.removeSuffix("EventTrigger")}"
            }

            override fun onEventFinished(screenId: String, event: EventSchema) {
                finished.update { it + event.id }
            }
        },
        initialTiles = initialTiles,
        applicationId = applicationId,
        additionalModule = additionalModule,
        data = navigationData,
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

    /** [run]s [events] and suspends until the runtime reports the last one finished, for events that leave the main thread. */
    suspend fun runToEnd(vararg events: EventSchema, data: Any? = null) {
        val before = finished.value.size
        run(*events, data = data)
        finished.first { done -> done.drop(before).contains(events.last().id) }
    }

    /**
     * Runs [event] as a `RunCancellableEvents` job, cancels the job with `CancelEvents` once [reached]
     * returns, and suspends until [event] has ended. [reached] waits for the point of the run to cancel at.
     */
    suspend fun cancelDuring(event: EventSchema, data: Any? = null, reached: suspend () -> Unit) {
        run(RunCancellableEventsEventSchema("job", EventTriggers.onClick(), persistentListOf(event), "job"), data = data)
        reached()
        run(CancelEventsEventSchema("cancelJob", EventTriggers.onClick(), null, "job"))
        finished.first { event.id in it }
    }
}

/** The [ScriptedEvent] that runs when its parent fires [trigger]. */
fun listener(id: String, trigger: EventTrigger) = ScriptedEvent(id, trigger)

/** Listeners for both outcomes, named `onSuccess` and `onFailure`. */
fun outcomes() = listOf(listener("onSuccess", EventTriggers.onSuccess()), listener("onFailure", EventTriggers.onFailure()))

/**
 * Runs [block] as a [TestCase] on a fresh [EventHarness] over [initialTiles], in virtual time with an unconfined main
 * dispatcher. With [storage], the screen runs over the real platform storage as [withTestStorage]
 * sets it up: a database of its own, an empty files root after the migration, and the graph as the
 * global Koin context.
 */
fun eventTest(
    initialTiles: List<TileSchema> = listOf(column("group")),
    storage: Boolean = false,
    additionalModule: Module = module { },
    navigationData: Map<String, Any>? = null,
    block: suspend TestCase<TestScope>.(EventHarness) -> Unit
) = withEventHarness(initialTiles, storage, additionalModule, navigationData) { harness -> testCase(this) { block(harness) } }

/** The harness of [eventTest] for a test whose phases run on something else than the [TestScope]. */
@OptIn(ExperimentalCoroutinesApi::class)
fun withEventHarness(
    initialTiles: List<TileSchema> = listOf(column("group")),
    storage: Boolean = false,
    additionalModule: Module = module { },
    navigationData: Map<String, Any>? = null,
    block: suspend TestScope.(EventHarness) -> Unit
) = runTest {
    Dispatchers.setMain(UnconfinedTestDispatcher(testScheduler))
    val harness = EventHarness(initialTiles, if (storage) "test${Random.nextLong().toULong()}" else "test", additionalModule, navigationData)
    try {
        if (storage) {
            startKoin(harness.screen.application)
            harness.screen.koin.get<StorageMigration>().run()
            harness.screen.koin.get<MosaicFileSystem>().deleteFile("")
        }
        block(harness)
    } finally {
        if (storage) {
            harness.screen.koin.getOrNull<MosaicRoomDatabase>()?.closeWhenIdle()
            stopKoin()
        }
        Dispatchers.resetMain()
    }
}
