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
import dev.catbit.mosaic.client.test.support.TileScreen
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.firesOnlyTheGesturesItDeclares
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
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
        forEachCase(listOf(16, 24, 48)) { size ->
            whenever { show(icon(IconSchema(name = "mail", size = size))) }

            then { assertEquals(IntSize(size, size), node().fetchSemanticsNode().size, "$size") }
        }
    }

    @Test
    fun withoutASizeTheGlyphIsDrawnAtTwentyFour() = tileScreenTest {
        val (sized, unsized) = whenever { listOf(24, null).map { looks(icon(IconSchema("mail", red, it))).boundsOf(redColor) } }

        then {
            fun size(bounds: List<Int>?) = assertNotNull(bounds).let { listOf(it[2] - it[0], it[3] - it[1]) }
            assertEquals(size(sized), size(unsized))
        }
    }

    @Test
    fun theGlyphGrowsWithTheSizeAndIsCentered() = tileScreenTest {
        suspend fun TileScreen.drawn(size: Int) = assertNotNull(looks(icon(IconSchema("mail", red, size))).boundsOf(redColor))

        val small = given { drawn(24) }

        val large = whenever { drawn(96) }

        then {
            assertTrue(large[2] - large[0] in 3 * (small[2] - small[0])..5 * (small[2] - small[0]), "$small, $large")
            assertEquals(large[0].toFloat(), 95f - large[2], 3f)
            assertEquals(large[1].toFloat(), 95f - large[3], 3f)
        }
    }

    @Test
    fun theNameAndTheStylePickTheGlyph() = tileScreenTest {
        val withoutStyle = given { looks(icon(IconSchema("mail", red, 96))) }

        val drawn = whenever {
            IconSchema.Style.entries.map { style -> "mail $style" to looks(icon(IconSchema("mail", red, 96, style))) } +
                ("home" to looks(icon(IconSchema("home", red, 96))))
        }

        then {
            drawn.forEachIndexed { index, (name, pixels) ->
                drawn.drop(index + 1).forEach { (other, otherPixels) -> assertFalse(pixels.sameAs(otherPixels), "$name looks like $other") }
            }
            assertTrue(drawn.first().second.sameAs(withoutStyle), "outlined is the default")
        }
    }

    @Test
    fun withoutAColorItTakesTheContentColor() = tileScreenTest {
        val onBackground = given { themeColor { onBackground } }

        val painted = given { looks(icon(IconSchema("mail", red, 96))) }

        val drawn = whenever { looks(icon(IconSchema("mail", size = 96))) }

        then {
            assertNotNull(drawn.boundsOf(onBackground))
            assertNull(drawn.boundsOf(redColor))
            assertNotNull(painted.boundsOf(redColor))
        }
    }

    @Test
    fun itIsReadByItsDescriptionAndSilentWithoutOne() = tileScreenTest {
        forEachCase(listOf(null, badge())) { badge ->
            given {
                show(icon(contentDescription = "Inbox", badge = badge))
                onAllNodes(hasContentDescription("Inbox"), useUnmergedTree = true).assertCountEquals(1)
            }

            whenever { show(icon(badge = badge)) }

            then { onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.ContentDescription), useUnmergedTree = true).assertCountEquals(0) }
        }
    }

    @Test
    fun aBadgeIsDrawnAtTheTopEndWithoutEnlargingTheTile() = tileScreenTest {
        given { show(icon(style = wrapStyle)) }

        val alone = given { node().fetchSemanticsNode().boundsInRoot }

        given { show(icon(badge = badge("9"))) }

        val bounds = whenever { node().fetchSemanticsNode().boundsInRoot }

        then {
            val badge = node("badge").fetchSemanticsNode().boundsInRoot
            assertEquals(alone, bounds)
            assertTrue(badge.center.x > bounds.center.x && badge.center.y < bounds.center.y, "$badge over $bounds")
            assertTrue(badge.left < bounds.right && badge.bottom > bounds.top, "$badge overlaps $bounds")
        }
    }

    @Test
    fun theBadgeIsAChildTileUpdateTilesReaches() = tileScreenTest {
        given {
            show(icon(badge = badge("9")))
            onNodeWithText("9", useUnmergedTree = true).assertExists()
        }

        whenever { update("content" to "10", id = "badge") }

        then {
            onNodeWithText("10", useUnmergedTree = true).assertExists()
            assertEquals("10", ((harness.screen.find(TILE) as IconTileSchema).badge as BadgeTileSchema).content)
        }
    }

    @Test
    fun updateTilesReplacesTheIcon() = tileScreenTest {
        given { show(icon()) }

        whenever { update("icon" to mapOf("name" to "home", "size" to 30)) }

        then {
            assertEquals(IntSize(30, 30), node().fetchSemanticsNode().size)
            assertEquals(IconSchema("home", size = 30), (harness.screen.find(TILE) as IconTileSchema).icon)
        }
    }

    @Test
    fun aTapAndALongPressFireTheirOwnTriggerOnlyWhenDeclared() = tileScreenTest {
        firesOnlyTheGesturesItDeclares { icon(events = it) }

        firesOnlyTheGesturesItDeclares { icon(events = it, badge = badge()) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        case("without a badge") { followsTheBaseContract { icon(visibility = it) } }
        case("with a badge") { followsTheBaseContract { icon(visibility = it, badge = badge("9")) } }
    }
}
