package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.text

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.performTouchInput
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.TILE
import dev.catbit.mosaic.client.test.support.followsTheBaseContract
import dev.catbit.mosaic.client.test.support.isNotInteractive
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.tileScreenTest
import dev.catbit.mosaic.client.test.support.wrapStyle
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.text.SimpleTextTileSchema
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SimpleTextTileTest : PlatformUiTest() {

    private fun simpleText(
        text: String,
        fields: WholeText = WholeText(),
        style: StyleSchema = wrapStyle,
        visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE
    ) = SimpleTextTileSchema(
        id = TILE,
        events = persistentListOf(listener("click", EventTriggers.onClick()), listener("long", EventTriggers.onLongPress())),
        style = style,
        searchableTerms = null,
        visibility = visibility,
        text = text,
        color = fields.color,
        typography = fields.typography,
        autoSize = fields.autoSize,
        fontSize = fields.fontSize,
        fontStyle = fields.fontStyle,
        fontWeight = fields.fontWeight,
        fontFamily = fields.fontFamily,
        letterSpacing = fields.letterSpacing,
        textDecoration = fields.textDecoration,
        textAlign = fields.textAlign,
        lineHeight = fields.lineHeight,
        overflow = fields.overflow,
        softWrap = fields.softWrap,
        maxLines = fields.maxLines,
        minLines = fields.minLines
    )

    private val wholeText = WholeTextChecks { text, fields, style -> simpleText(text, fields, style) }

    @Test
    fun eachWholeTextFieldSetsItsOwnProperty() = wholeText.eachFieldSetsItsOwnProperty()

    @Test
    fun typographyIsTheBaseTheOtherFieldsOverride() = wholeText.typographyIsTheBaseTheOtherFieldsOverride()

    @Test
    fun withoutFieldsItKeepsTheStyleAroundIt() = wholeText.withoutFieldsItKeepsTheStyleAroundIt()

    @Test
    fun autoSizePicksTheLargestSizeThatFits() = wholeText.autoSizePicksTheLargestSizeThatFits()

    @Test
    fun softWrapMaxLinesAndMinLinesDecideTheLines() = wholeText.softWrapMaxLinesAndMinLinesDecideTheLines()

    @Test
    fun overflowDecidesWhatHappensToTheTextThatDoesNotFit() = wholeText.overflowDecidesWhatHappensToTheTextThatDoesNotFit()

    @Test
    fun itShowsItsTextAndUpdateTilesReplacesIt() = tileScreenTest {
        given {
            show(simpleText("Before **as is**"))
            node().assertTextEquals("Before **as is**")
        }

        whenever { update("text" to "After") }

        then { node().assertTextEquals("After") }
    }

    @Test
    fun itsEventsNeverFire() = tileScreenTest {
        given { show(simpleText("Tap me")) }

        whenever {
            node().assert(isNotInteractive).performTouchInput { click() }.performTouchInput { longClick() }
            waitForIdle()
        }

        then { assertEquals(emptyList(), harness.ran) }
    }

    @Test
    fun itFollowsTheBaseContract() = tileScreenTest {
        followsTheBaseContract { simpleText("Text", visibility = it) }
    }
}
