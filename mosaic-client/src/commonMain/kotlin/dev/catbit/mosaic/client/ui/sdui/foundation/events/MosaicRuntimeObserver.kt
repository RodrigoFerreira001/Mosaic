package dev.catbit.mosaic.client.ui.sdui.foundation.events

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger

/**
 * Optional listener for what a screen's event machinery does, in the order it happens. Nothing in
 * `mosaic-client` binds one: the runtime looks it up with Koin's `getOrNull` and, when no binding
 * exists, calls nothing at all, so an app that does not register one behaves exactly as before.
 * A host registers it through `MosaicDependencyInjectionConfig.additionalKoinModule`
 * (`single<MosaicRuntimeObserver> { MyObserver() }`); `mosaic-server-test` uses it to build the
 * timeline of a test session.
 *
 * Every callback runs on the thread and coroutine of the code it reports, in line, before that code
 * continues, so an implementation must return quickly and must not throw. All methods default to
 * doing nothing.
 */
interface MosaicRuntimeObserver {

    /**
     * A tile fired a trigger: called from `TileRenderingScope.triggerEvent` (through the screen's
     * state holder) every time, whether or not any of the tile's events listens to it, right before
     * the matching events start.
     *
     * @param screenId id of the screen the tile belongs to.
     * @param tileId id of the tile whose interaction fired.
     * @param trigger the trigger the tile fired.
     */
    fun onTileTriggered(screenId: String, tileId: String, trigger: EventTrigger) {}

    /**
     * An event's runner is about to run, from `EventManager.runEvent`.
     *
     * @param screenId id of the screen whose `EventManager` runs it.
     * @param event the event about to run.
     */
    fun onEventStarted(screenId: String, event: EventSchema) {}

    /**
     * The same moment as the two-argument [onEventStarted], with the tile that started the event.
     * By default it calls the two-argument version, so an observer written before it keeps working.
     *
     * @param screenId id of the screen whose `EventManager` runs it.
     * @param event the event about to run.
     * @param originTileId id of the tile whose interaction started [event] directly, the same tile
     * [onTileTriggered] reported just before; `null` for every other event (a child started by its
     * parent's trigger, a screen's own event, an event run inline).
     */
    fun onEventStarted(screenId: String, event: EventSchema, originTileId: String?) {
        onEventStarted(screenId, event)
    }

    /**
     * An event's runner returned or threw, from `EventManager.runEvent`. Paired with
     * [onEventStarted]; for an event that waits (a countdown, a network call) it comes when the waiting
     * ends.
     *
     * @param screenId id of the screen whose `EventManager` ran it.
     * @param event the event that finished.
     */
    fun onEventFinished(screenId: String, event: EventSchema) {}

    /**
     * A running event fired a trigger, from `EventRunningScope.onTrigger`, before the child events
     * listening to it start. Called whether or not any child listens to it.
     *
     * @param screenId id of the screen the event runs on.
     * @param eventId id of the event that fired the trigger.
     * @param trigger the trigger fired.
     */
    fun onTriggerFired(screenId: String, eventId: String, trigger: EventTrigger) {}
}
