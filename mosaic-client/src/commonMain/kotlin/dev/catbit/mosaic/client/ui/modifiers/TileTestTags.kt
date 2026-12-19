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

/**
 * Test tag of the app-level failure screen `MosaicApplication` shows when it cannot start: the
 * initial graph could not be loaded, or anything else on the way to the first screen failed.
 */
const val APP_FAILURE_TEST_TAG = "mosaic::failure"

/**
 * Test tag of the failure screen's retry button ("Try again"). The button is disabled while a retry
 * is in flight. `mosaic-server-test` takes an enabled button with this tag as the sign that the app
 * gave up starting.
 */
const val APP_FAILURE_RETRY_TEST_TAG = "mosaic::failure/retry"
