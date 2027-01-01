package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

internal class FakeBrowserApi(initialFragment: String = "", initialState: String? = null) : BrowserApi {

    data class Entry(val fragment: String, val state: String?)

    val entries = mutableListOf(Entry(initialFragment, initialState))
    var index = 0
        private set
    var leftThePage = false
        private set

    private val signal = MutableSharedFlow<Unit>(extraBufferCapacity = 64, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    override val fragment get() = entries[index].fragment
    override val state get() = entries[index].state
    override val changes = signal.asSharedFlow()
    val length get() = entries.size
    val listeners get() = signal.subscriptionCount.value
    val canGoForward get() = index < entries.lastIndex

    override fun push(fragment: String, state: String) {
        while (entries.lastIndex > index) entries.removeAt(entries.lastIndex)
        entries.add(Entry(fragment, state))
        index++
    }

    override fun replace(fragment: String, state: String) {
        entries[index] = Entry(fragment, state)
    }

    override fun go(delta: Int) {
        val target = index + delta
        if (target < 0) {
            leftThePage = true
            return
        }
        if (target > entries.lastIndex) return
        index = target
        signal.tryEmit(Unit)
    }

    fun back() = go(-1)

    fun forward() = go(1)

    fun type(fragment: String) {
        while (entries.lastIndex > index) entries.removeAt(entries.lastIndex)
        entries.add(Entry(fragment, null))
        index++
        signal.tryEmit(Unit)
    }
}
