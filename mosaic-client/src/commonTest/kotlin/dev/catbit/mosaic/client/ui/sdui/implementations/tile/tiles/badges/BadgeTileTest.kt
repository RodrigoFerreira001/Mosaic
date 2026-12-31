package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.badges

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.at
import dev.catbit.mosaic.client.test.support.blueColor
import dev.catbit.mosaic.client.test.support.boundsOf
import dev.catbit.mosaic.client.test.support.colorsAmong
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.redColor
import dev.catbit.mosaic.client.test.support.themeColor
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.badges.BadgeTileSchema
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class BadgeTileTest : PlatformUiTest() {

    private val red = ColorSchema.Hex("#FF0000")

    private fun badge(
        content: String? = null,
        containerColor: ColorSchema? = null,
        contentColor: ColorSchema? = null,
        events: List<EventSchema>? = null,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = BadgeTileSchema(TILE, events?.toPersistentList(), wrapStyle, null, visibility, content, containerColor, contentColor)

    @Test
    fun withoutContentItIsASmallDot() = tileScreenTest {
        val dot = whenever { looks(badge()) }

        then {
            assertEquals(6 to 6, dot.width to dot.height)
            assertEquals(themeColor { error }, dot.at(3, 3))
        }
    }

    @Test
    fun withContentItIsAPillWithThatText() = tileScreenTest {
        val short = given { looks(badge("8")) }

        given { onNode(hasText("8")).assertExists() }

        val long = whenever { looks(badge("1234567890")) }

        then {
            onNode(hasText("1234567890")).assertExists()
            assertEquals(16 to 16, short.width to short.height)
            assertEquals(16, long.height)
            assertTrue(long.width > 32, "a long text widens it: ${long.width}")
            assertNotNull(long.boundsOf(themeColor { error }))
        }
    }

    @Test
    fun containerColorAndContentColorPaintTheBadgeAndItsText() = tileScreenTest(density = 4f) {
        val map = whenever { looks(badge("888", containerColor = red, contentColor = ColorSchema.Hex("#0000FF"))) }

        then {
            assertNotNull(map.boundsOf(redColor))
            assertNotNull(map.boundsOf(blueColor))
            assertNull(map.boundsOf(themeColor { error }))
        }
    }

    @Test
    fun withoutAContentColorTheTextFollowsTheContainerColor() = tileScreenTest(density = 4f) {
        val table = given {
            mapOf(
                badge("888") to themeColor { onError },
                badge("888", containerColor = ColorSchema.Theme(ColorSchema.Theme.Color.PRIMARY_CONTAINER)) to themeColor { onPrimaryContainer }
            )
        }

        forEachCase(table) { (tile, content) ->
            val drawn = whenever { looks(tile) }

            then { assertEquals(setOf(content), drawn.colorsAmong(table.values.toSet())) }
        }
    }

    @Test
    fun aTapFiresOnlyOnClickAndALongPressOnlyOnLongPressWithoutData() = tileScreenTest {
        given {
            show(badge("888", events = listOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress()))))
            node().performTouchInput { click() }
            waitForIdle()
            assertEquals<List<Pair<String, Any?>>>(listOf("click" to null), harness.received)
        }

        whenever {
            node().performTouchInput { longClick() }
            waitForIdle()
        }

        then { assertEquals<List<Pair<String, Any?>>>(listOf("click" to null, "long" to null), harness.received) }
    }

    @Test
    fun withoutAnEventForThemItOffersNoClickAndNoLongPress() = tileScreenTest {
        whenever { show(badge("888", events = listOf(listener("display", EventTriggers.onDisplay())))) }

        then {
            node().assert(isNotInteractive)
            assertEquals(emptyList(), harness.ran)
        }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { badge("888", visibility = it, events = listOf(listener("click", EventTriggers.onClick()))) }
    }
}
