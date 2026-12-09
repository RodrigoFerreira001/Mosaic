package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import androidx.compose.runtime.Composable
import org.koin.compose.koinInject

/**
 * An item of a selection tile that stands for a screen: [screenId] on [navigatorId] (`null` is `root`).
 */
class NavigationBoundItem(
    val id: String,
    val screenId: String?,
    val navigatorId: String?
)

/**
 * Resolves which item a selection tile (navigation bar, rail, tabs) highlights.
 *
 * Without any item bound to a screen the answer is [selectedId], untouched. With bound items the
 * stack of each item's navigator is read from the top down and the first screen that belongs to an
 * item decides, so the highlight follows deep links, the address bar, restoration and back
 * navigation. A detail pushed over a tab belongs to no item, and the tab below it stays
 * highlighted. When no screen of any stack belongs to an item, [selectedId] applies.
 */
@Composable
fun resolveNavigationBoundSelection(items: List<NavigationBoundItem>, selectedId: String): String {
    if (items.none { it.screenId != null }) return selectedId
    val navigators = koinInject<NavigatorsHolder>()
    val bound = items.filter { it.screenId != null }
    val navigatorIds = bound.map { it.navigatorId ?: NavigatorsHolder.ROOT_NAVIGATOR_ID }.distinct()
    val nearest = navigatorIds.firstNotNullOfOrNull { navigatorId ->
        navigators.screenIdsFromTop(navigatorId).firstNotNullOfOrNull { screenId ->
            bound.firstOrNull { (it.navigatorId ?: NavigatorsHolder.ROOT_NAVIGATOR_ID) == navigatorId && it.screenId == screenId }?.id
        }
    }
    return nearest ?: selectedId
}

/**
 * Whether a lone item that stands for [screenId] is selected: `true` while that screen is on top of
 * [navigatorId] (`null` is `root`). Without a [screenId] the answer is [selected], untouched. Unlike
 * [resolveNavigationBoundSelection] it has no sibling items to remember, so it is `false` while a
 * screen of no item is on top.
 */
@Composable
fun resolveNavigationBoundSelected(screenId: String?, navigatorId: String?, selected: Boolean): Boolean {
    if (screenId == null) return selected
    val navigators = koinInject<NavigatorsHolder>()
    return navigators.topScreenId(navigatorId ?: NavigatorsHolder.ROOT_NAVIGATOR_ID) == screenId
}
