package dev.catbit.mosaic.server.test

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import kotlin.test.fail

/**
 * A tile (or an item of a tile) of the running app, found by the test tag its renderer gives it:
 * the tile's id, or `"<tileId>/<itemId>"` for an item. Nothing is looked up until a verb runs, so
 * the same handle can be used before and after the screen changes.
 *
 * Assertions fail with a message that names the id, what was expected and what was found; a tile
 * that is not on screen fails listing the ids that are. Interactions run the real Compose input
 * handlers and wait until Compose is idle, without moving the virtual clock.
 */
@OptIn(ExperimentalTestApi::class)
class MosaicTile internal constructor(
    private val session: MosaicTestSession,
    private val tag: String,
    private val name: String
) {
    private val ui get() = session.ui

    /**
     * The nodes that carry the tag. When there are several, the copies Compose hides from
     * accessibility are left out: a medium or large top bar draws its title once per state.
     */
    private fun nodes(): List<SemanticsNode> {
        val tagged = ui.onAllNodes(hasTestTag(tag), useUnmergedTree = true).fetchSemanticsNodes(atLeastOneRootRequired = false)
        return if (tagged.size > 1) tagged.filterNot(::isHiddenCopy).ifEmpty { tagged } else tagged
    }

    private fun isHiddenCopy(node: SemanticsNode): Boolean =
        generateSequence(node.parent) { it.parent }.any { it.config.isClearingSemantics }

    private fun matcher(node: SemanticsNode): SemanticsMatcher =
        hasTestTag(tag) and SemanticsMatcher("is the node ${node.id}") { it.id == node.id }

    private fun interaction(): SemanticsNodeInteraction {
        val found = nodes()
        if (found.isEmpty()) fail("$name is not on screen ${screenName()}. Ids on screen: ${presentIds()}")
        if (found.size > 1) fail("$name matches ${found.size} nodes; tile ids must be unique on a screen")
        return ui.onNode(matcher(found.single()), useUnmergedTree = true)
    }

    private fun node(): SemanticsNode = interaction().fetchSemanticsNode()

    private fun screenName() = session.currentScreen.let { if (it == null) "(no screen yet)" else "'$it'" }

    private fun presentIds(): List<String> =
        ui.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.TestTag), useUnmergedTree = true)
            .fetchSemanticsNodes(atLeastOneRootRequired = false)
            .mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
            .filter { it != DEVICE_TAG }
            .distinct()

    /** Whether the tile is on screen now (composed, visible or not). */
    val exists: Boolean get() = nodes().isNotEmpty()

    /** Every text the tile shows, its own and its children's, in layout order. */
    val texts: List<String>
        get() {
            val collected = mutableListOf<String>()
            fun collect(node: SemanticsNode) {
                node.config.getOrNull(SemanticsProperties.Text)?.forEach { collected += it.text }
                node.config.getOrNull(SemanticsProperties.EditableText)?.let { collected += it.text }
                node.children.forEach(::collect)
            }
            collect(node())
            return collected
        }

    /** Fails unless the tile is on screen. */
    fun assertExists(): MosaicTile = apply { interaction() }

    /** Fails if the tile is on screen. */
    fun assertDoesNotExist(): MosaicTile = apply {
        if (exists) fail("$name was expected not to be on screen ${screenName()}, but it is")
    }

    /** Fails unless the tile is on screen and displayed (not `INVISIBLE`, not clipped away, not scrolled out). */
    fun assertVisible(): MosaicTile = apply {
        val interaction = interaction()
        if (!interaction.isDisplayed()) fail("$name was expected to be visible on screen ${screenName()}, but it is hidden")
    }

    /** Fails if the tile is displayed. A tile that is not on screen at all (`GONE`) counts as hidden. */
    fun assertHidden(): MosaicTile = apply {
        if (exists && interaction().isDisplayed()) {
            fail("$name was expected to be hidden on screen ${screenName()}, but it is visible")
        }
    }

    /** Fails unless the tile shows [expected], as one of its texts or, with [substring], inside one. */
    fun assertText(expected: String, substring: Boolean = false): MosaicTile = apply {
        val actual = texts
        val matches = if (substring) actual.any { expected in it } else expected in actual
        if (!matches) fail("$name was expected to show ${if (substring) "a text containing " else ""}'$expected', but shows $actual")
    }

    /** Fails unless the tile is enabled. */
    fun assertEnabled(): MosaicTile = apply {
        if (!enabled()) fail("$name was expected to be enabled, but it is disabled")
    }

    /** Fails unless the tile is disabled. */
    fun assertDisabled(): MosaicTile = apply {
        if (enabled()) fail("$name was expected to be disabled, but it is enabled")
    }

    private fun enabled(): Boolean {
        fun interactive(node: SemanticsNode): SemanticsNode? =
            if (SemanticsActions.OnClick in node.config) node
            else node.children.asSequence().mapNotNull(::interactive).firstOrNull()
        val target = interactive(node()) ?: node()
        return SemanticsProperties.Disabled !in target.config
    }

    /** Clicks the tile, as a tap at its center. */
    fun click(): MosaicTile = apply {
        interaction().performClick()
        ui.waitForIdle()
    }

    /** Long-presses the tile at its center. */
    fun longPress(): MosaicTile = apply {
        interaction().performTouchInput { longClick() }
        ui.waitForIdle()
    }

    /** Types [text] into the tile's text field (the tile itself or the field inside it), after what it holds. */
    fun type(text: String): MosaicTile = apply {
        textField().performTextInput(text)
        ui.waitForIdle()
    }

    /** Clears the tile's text field. */
    fun clearText(): MosaicTile = apply {
        textField().performTextClearance()
        ui.waitForIdle()
    }

    private fun textField(): SemanticsNodeInteraction {
        val self = interaction()
        val node = self.fetchSemanticsNode()
        if (SemanticsActions.SetText in node.config) return self
        val inside = ui.onAllNodes(hasSetTextAction() and hasAnyAncestor(matcher(node)), useUnmergedTree = true)
        if (inside.fetchSemanticsNodes(atLeastOneRootRequired = false).isEmpty()) fail("$name has no text field to type into")
        return inside[0]
    }

    /** Scrolls the containers around the tile until it is in view. */
    fun scrollTo(): MosaicTile = apply {
        interaction().performScrollTo()
        ui.waitForIdle()
    }

    /** Swipes up across the tile (scrolls its content down). */
    fun swipeUp(): MosaicTile = swipe { swipeUp() }

    /** Swipes down across the tile (scrolls its content up, or pulls to refresh). */
    fun swipeDown(): MosaicTile = swipe { swipeDown() }

    /** Swipes left across the tile. */
    fun swipeLeft(): MosaicTile = swipe { swipeLeft() }

    /** Swipes right across the tile. */
    fun swipeRight(): MosaicTile = swipe { swipeRight() }

    private fun swipe(gesture: androidx.compose.ui.test.TouchInjectionScope.() -> Unit) = apply {
        interaction().performTouchInput(gesture)
        ui.waitForIdle()
    }

    /** The tile as an image, at its bounds on screen. Fails like [MosaicTestSession.capture] for a device larger than the test window. */
    fun capture(): ImageBitmap {
        session.requireCapturable()
        ui.waitForIdle()
        return interaction().captureToImage()
    }

    /** Captures the tile and fails unless it matches the golden [name]; see [assertMatchesGolden]. */
    fun assertMatchesGolden(
        name: String,
        tolerance: GoldenTolerance = GoldenTolerance(),
        config: GoldenConfig = GoldenConfig()
    ): MosaicTile = apply { capture().assertMatchesGolden(name, tolerance, config) }
}
