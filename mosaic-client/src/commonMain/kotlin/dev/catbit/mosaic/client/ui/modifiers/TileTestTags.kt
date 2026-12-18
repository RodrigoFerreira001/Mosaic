package dev.catbit.mosaic.client.ui.modifiers

/**
 * Test tag of one item of a tile that renders a list of items with ids of their own — the items
 * whose id travels in an item trigger (`OnMenuItemClick`, `OnDropdownListItemSelected`,
 * `OnTabItemClick`, `OnNavigationBarItemClick`, `OnNavigationRailItemClick`,
 * `OnSegmentedButtonItemClick`, `OnButtonGroupItemClick`, `OnSplitButtonItemClick`,
 * `OnFabMenuItemClick`). The renderer of each of those tiles puts this tag on the item's own
 * composable, next to the tile's own tag, which is the tile id itself.
 *
 * The tag is `"<tileId>/<itemId>"`, so a test finds the item `save` of the menu `actions` with
 * `onNodeWithTag("actions/save")`. `mosaic-server-test` builds the same tag through this function.
 *
 * @param tileId id of the tile that owns the item.
 * @param itemId id of the item, as the tile's schema declares it.
 */
fun itemTestTag(tileId: String, itemId: String) = "$tileId/$itemId"
