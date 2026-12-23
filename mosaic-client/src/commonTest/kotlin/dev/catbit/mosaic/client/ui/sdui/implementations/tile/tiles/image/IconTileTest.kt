package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.IntSize
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.sameAs
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.flow.drop
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class IconTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun icon(
        icon: IconSchema = IconSchema(name = "mail", color = red, size = 48),
        contentDescription: String? = null,
        badge: TileSchema? = null,
        style: StyleSchema = wrapStyle,
        events: List<EventSchema> = emptyList(),
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = IconTileSchema(
        id = TILE,
        events = events.toPersistentList(),
        style = style,
        searchableTerms = null,
        visibility = visibility,
        icon = icon,
        contentDescription = contentDescription,
        badge = badge
    )

    private fun badge(content: String? = null) = BadgeTileSchema(
        id = "badge",
        events = persistentListOf(),
        style = wrapStyle,
        searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE,
        content = content,
        containerColor = ColorSchema.Hex("#0000FF")
    )

    @Test
    fun theTileIsASquareOfTheIconSize() = tileScreenTest {
        listOf(16, 24, 48).forEach { size ->
            show(icon(IconSchema(name = "mail", size = size)))
            assertEquals(IntSize(size, size), node().fetchSemanticsNode().size)
        }
    }

    @Test
    fun withoutASizeTheGlyphIsDrawnAtTwentyFour() = tileScreenTest {
        val sized = assertNotNull(looks(icon(IconSchema("mail", red, 24))).boundsOf(redColor))
        val unsized = assertNotNull(looks(icon(IconSchema("mail", red))).boundsOf(redColor))

        assertEquals(listOf(sized[2] - sized[0], sized[3] - sized[1]), listOf(unsized[2] - unsized[0], unsized[3] - unsized[1]))
    }

    @Test
    fun theGlyphGrowsWithTheSizeAndIsCentered() = tileScreenTest {
        suspend fun drawn(size: Int) = assertNotNull(looks(icon(IconSchema("mail", red, size))).boundsOf(redColor))
        val small = drawn(24)
        val large = drawn(96)

        assertTrue(large[2] - large[0] in 3 * (small[2] - small[0])..5 * (small[2] - small[0]), "$small, $large")
        assertEquals(large[0].toFloat(), 95f - large[2], 3f)
        assertEquals(large[1].toFloat(), 95f - large[3], 3f)
    }

    @Test
    fun theNameAndTheStylePickTheGlyph() = tileScreenTest {
        val drawn = IconSchema.Style.entries.map { style -> "mail $style" to looks(icon(IconSchema("mail", red, 96, style))) } +
            ("home" to looks(icon(IconSchema("home", red, 96))))

        drawn.forEachIndexed { index, (name, pixels) ->
            drawn.drop(index + 1).forEach { (other, otherPixels) -> assertFalse(pixels.sameAs(otherPixels), "$name looks like $other") }
        }
        assertTrue(drawn.first().second.sameAs(looks(icon(IconSchema("mail", red, 96)))), "outlined is the default")
    }

    @Test
    fun withoutAColorItTakesTheContentColor() = tileScreenTest {
        val onBackground = themeColor { onBackground }
        val drawn = looks(icon(IconSchema("mail", size = 96)))

        assertNotNull(drawn.boundsOf(onBackground))
        assertNull(drawn.boundsOf(redColor))
        assertNotNull(looks(icon(IconSchema("mail", red, 96))).boundsOf(redColor))
    }

    @Test
    fun itIsReadByItsDescriptionAndSilentWithoutOne() = tileScreenTest {
        listOf(null, badge()).forEach { badge ->
            show(icon(contentDescription = "Inbox", badge = badge))
            onAllNodes(hasContentDescription("Inbox"), useUnmergedTree = true).assertCountEquals(1)

            show(icon(badge = badge))
            onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription), useUnmergedTree = true).assertCountEquals(0)
        }
    }

    @Test
    fun aBadgeIsDrawnAtTheTopEndWithoutEnlargingTheTile() = tileScreenTest {
        show(icon(style = wrapStyle))
        val alone = node().fetchSemanticsNode().boundsInRoot

        show(icon(badge = badge("9")))
        val bounds = node().fetchSemanticsNode().boundsInRoot
        val badge = node("badge").fetchSemanticsNode().boundsInRoot

        assertEquals(alone, bounds)
        assertTrue(badge.center.x > bounds.center.x && badge.center.y < bounds.center.y, "$badge over $bounds")
        assertTrue(badge.left < bounds.right && badge.bottom > bounds.top, "$badge overlaps $bounds")
    }

    @Test
    fun theBadgeIsAChildTileUpdateTilesReaches() = tileScreenTest {
        show(icon(badge = badge("9")))
        onNodeWithText("9", useUnmergedTree = true).assertExists()

        update("content" to "10", id = "badge")

        onNodeWithText("10", useUnmergedTree = true).assertExists()
        assertEquals("10", ((harness.screen.find(TILE) as IconTileSchema).badge as BadgeTileSchema).content)
    }

    @Test
    fun updateTilesReplacesTheIcon() = tileScreenTest {
        show(icon())
        update("icon" to mapOf("name" to "home", "size" to 30))

        assertEquals(IntSize(30, 30), node().fetchSemanticsNode().size)
        assertEquals(IconSchema("home", size = 30), (harness.screen.find(TILE) as IconTileSchema).icon)
    }

    @Test
    fun aTapAndALongPressFireTheirOwnTriggerOnlyWhenDeclared() = tileScreenTest {
        firesOnlyTheGesturesItDeclares { icon(events = it) }
        firesOnlyTheGesturesItDeclares { icon(events = it, badge = badge()) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { icon(visibility = it) }
        followsTheBaseContract { icon(visibility = it, badge = badge("9")) }
    }
}
