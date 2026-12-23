package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema

/** The parts of a menu item that have a color of their own. */
enum class MenuItemPart { LABEL, LEADING, TRAILING }

/** An icon that is a filled square, without a color of its own, so that it takes the one the item gives it. */
val menuItemIcon = IconSchema("stop")

/** The color of each part of the menu item tagged [tag], which says [label] and has a [menuItemIcon] on each side. */
@OptIn(ExperimentalTestApi::class)
fun TileScreen.menuItemColors(tag: String, label: String): Map<MenuItemPart, Color> {
    val pixels = pixels(tag)
    val background = pixels.at(pixels.width - 4, pixels.height / 2)
    val text = onNodeWithText(label, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.translate(-node(tag).fetchSemanticsNode().boundsInRoot.topLeft)
    val lines = text.top.toInt() until text.bottom.toInt()
    return mapOf(
        MenuItemPart.LABEL to (text.left.toInt() until text.right.toInt()),
        MenuItemPart.LEADING to (0 until text.left.toInt()),
        MenuItemPart.TRAILING to (pixels.width - 48 until pixels.width - 4)
    ).mapValues { pixels.drawnOver(background, it.value, lines) }
}
