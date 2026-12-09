package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotRecorder
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationSnapshotRecorderTest {

    private val recorder = NavigationSnapshotRecorder()

    private fun e(screen: String) = EntrySnapshot(screen, emptyMap(), screen)

    private fun live(root: List<String>, nested: Map<String, List<String>> = emptyMap()) =
        NavigationSnapshot(root.map(::e), nested.mapValues { (_, v) -> v.map(::e) })

    @Test
    fun `a nested stack survives while another screen covers its host`() {
        recorder.record(live(listOf("home"), mapOf("tabs" to listOf("tiles"))))
        val covered = recorder.record(live(listOf("home", "detail")))
        assertEquals(listOf("tiles"), covered.nested.getValue("tabs").map { it.screenId })
    }

    @Test
    fun `a nested stack is dropped when its host is popped`() {
        recorder.record(live(listOf("home", "settings"), mapOf("sub" to listOf("a"))))
        val popped = recorder.record(live(listOf("home")))
        assertEquals(emptyMap(), popped.nested)
    }

    @Test
    fun `a live nested stack replaces the remembered one`() {
        recorder.record(live(listOf("home"), mapOf("tabs" to listOf("about"))))
        val changed = recorder.record(live(listOf("home"), mapOf("tabs" to listOf("about", "events"))))
        assertEquals(listOf("about", "events"), changed.nested.getValue("tabs").map { it.screenId })
    }
}
