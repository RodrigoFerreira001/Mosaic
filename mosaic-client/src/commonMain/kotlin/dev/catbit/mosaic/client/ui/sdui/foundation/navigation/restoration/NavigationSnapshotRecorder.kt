package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

/**
 * Turns the live navigator tree into the snapshot worth storing. A navigator hosted by a screen
 * that another screen covers is disposed while the host stays in the root stack, so it vanishes
 * from the live tree although coming back must show it as it was. The recorder keeps the last
 * entries seen for such a navigator for as long as the root stack is at least as deep as it was
 * when the navigator was last live — popping below that depth removes the host, and the navigator
 * with it.
 */
internal class NavigationSnapshotRecorder {

    private class Remembered(val entries: List<EntrySnapshot>, val rootDepth: Int)

    private val remembered = mutableMapOf<String, Remembered>()

    fun record(live: NavigationSnapshot): NavigationSnapshot {
        val depth = live.root.size
        live.nested.forEach { (id, entries) -> remembered[id] = Remembered(entries, depth) }
        remembered.entries.removeAll { (id, kept) -> id !in live.nested && depth < kept.rootDepth }
        return live.copy(nested = remembered.mapValues { it.value.entries })
    }
}
