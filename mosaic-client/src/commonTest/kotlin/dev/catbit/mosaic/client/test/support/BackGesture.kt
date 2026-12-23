package dev.catbit.mosaic.client.test.support

import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner

/** The back gesture of the platform, made by the test. */
class BackGesture : NavigationEventDispatcherOwner {
    private val input = DirectNavigationEventInput()
    override val navigationEventDispatcher = NavigationEventDispatcher().apply { addInput(input) }

    /** Starts the gesture and drags it to [progress], from 0 to 1, without letting go. */
    fun drag(progress: Float) {
        input.backStarted(NavigationEvent(progress = 0f))
        input.backProgressed(NavigationEvent(progress = progress))
    }

    /** Lets the gesture go, which goes back. */
    fun release() = input.backCompleted()
}
