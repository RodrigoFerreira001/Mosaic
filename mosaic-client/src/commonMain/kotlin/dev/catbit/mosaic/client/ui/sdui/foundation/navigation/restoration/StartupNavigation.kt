package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

import dev.catbit.mosaic.client.logger.MosaicLogger

/**
 * Decides which navigator tree the app starts from, given what a link asks for and what the store
 * remembers:
 *
 * - a link that resolves to the stored location (the stored root stack starts with the link's root
 *   stack, or ends in the same screen and arguments, so a reload of the address bar that describes
 *   the stored location counts) → the stored tree, because the link was only the way back in;
 * - any other link that resolves → the link's tree;
 * - no link, or a link that matches nothing → the stored tree;
 * - nothing stored → `null`, the graph's start entry.
 *
 * A stored tree that cannot be decoded is discarded and logged. Stored root entries whose screen
 * the graph no longer declares are dropped and logged; a tree left with no root entry is discarded.
 */
internal object StartupNavigation {

    fun choose(
        linkTree: NavigationSnapshot?,
        stored: String?,
        rootScreenIds: Set<String>,
        store: NavigationStateStore,
        logger: MosaicLogger
    ): NavigationSnapshot? {
        val storedTree = stored?.let { readStored(it, rootScreenIds, store, logger) }
        return when {
            linkTree == null -> storedTree
            storedTree != null && isSameLocation(linkTree, storedTree) -> storedTree
            else -> linkTree
        }
    }

    private fun readStored(
        encoded: String,
        rootScreenIds: Set<String>,
        store: NavigationStateStore,
        logger: MosaicLogger
    ): NavigationSnapshot? {
        val decoded = NavigationSnapshotCodec.decode(encoded).getOrElse {
            logger.warn("Stored navigation state discarded: it cannot be read (${it.message})")
            store.clear()
            return null
        }
        val known = decoded.root.filter { it.screenId in rootScreenIds }
        val dropped = decoded.root.size - known.size
        if (dropped > 0) {
            logger.warn("Stored navigation state: dropped $dropped entries whose screen the graph no longer declares")
        }
        if (known.isEmpty()) {
            logger.warn("Stored navigation state discarded: no known screen is left")
            store.clear()
            return null
        }
        return if (dropped == 0) decoded else decoded.copy(root = known)
    }

    private fun isSameLocation(link: NavigationSnapshot, stored: NavigationSnapshot): Boolean {
        val linkTop = link.root.lastOrNull()
        val storedTop = stored.root.lastOrNull()
        if (linkTop != null && storedTop != null && linkTop.screenId == storedTop.screenId && linkTop.arguments == storedTop.arguments) {
            return true
        }
        if (link.root.size > stored.root.size) return false
        return link.root.indices.all {
            link.root[it].screenId == stored.root[it].screenId &&
                link.root[it].arguments == stored.root[it].arguments
        }
    }
}
