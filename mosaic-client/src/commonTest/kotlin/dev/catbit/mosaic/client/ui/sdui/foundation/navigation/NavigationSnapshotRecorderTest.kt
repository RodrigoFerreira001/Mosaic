package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshotRecorder
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class NavigationSnapshotRecorderTest {

    private val recorder = NavigationSnapshotRecorder()

    private fun e(screen: String) = EntrySnapshot(screen, emptyMap(), screen)

    private fun live(root: List<String>, nested: Map<String, List<String>> = emptyMap()) =
        NavigationSnapshot(root.map(::e), nested.mapValues { (_, v) -> v.map(::e) })

    @Test
    fun `a nested stack survives while another screen covers its host`() = testCase {
        given { recorder.record(live(listOf("home"), mapOf("tabs" to listOf("tiles")))) }

        val covered = whenever { recorder.record(live(listOf("home", "detail"))) }

        then { assertEquals(listOf("tiles"), covered.nested.getValue("tabs").map { it.screenId }) }
    }

    @Test
    fun `a nested stack is dropped when its host is popped`() = testCase {
        given { recorder.record(live(listOf("home", "settings"), mapOf("sub" to listOf("a")))) }

        val popped = whenever { recorder.record(live(listOf("home"))) }

        then { assertEquals(emptyMap(), popped.nested) }
    }

    @Test
    fun `a live nested stack replaces the remembered one`() = testCase {
        given { recorder.record(live(listOf("home"), mapOf("tabs" to listOf("about")))) }

        val changed = whenever { recorder.record(live(listOf("home"), mapOf("tabs" to listOf("about", "events")))) }

        then { assertEquals(listOf("about", "events"), changed.nested.getValue("tabs").map { it.screenId }) }
    }
}
