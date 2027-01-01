package dev.catbit.mosaic.client.application

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.support.composeTestCase
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class MosaicApplicationWasmJsTest {

    @Test
    fun theContentIsShownAsItIs() = composeTestCase {
        whenever { setContent { PlatformWrapper("app") { Text("content") } } }

        then { onNodeWithText("content").assertIsDisplayed() }
    }

    @Test
    fun aSelectionPastTheEndOfTheTextStopsAtTheEnd() = composeTestCase {
        given { setContent { PlatformWrapper("app") { Text("content") } } }

        forEachCase(
            listOf(
                listOf(5, 9) to "2,2",
                listOf(0, 3) to "0,2",
                listOf(1, 2) to "1,2"
            )
        ) { (offsets, selected) ->
            val selection = whenever { selectInTwoLetters(offsets[0], offsets[1]) }

            then { assertEquals(selected, selection) }
        }
    }
}

@JsFun("""(from, to) => {
    const element = document.createElement('div');
    element.textContent = 'ab';
    document.body.appendChild(element);
    try {
        const selection = window.getSelection();
        selection.setBaseAndExtent(element.firstChild, from, element.firstChild, to);
        return selection.anchorOffset + ',' + selection.focusOffset;
    } catch (e) {
        return e.name;
    } finally {
        element.remove();
    }
}""")
private external fun selectInTwoLetters(from: Int, to: Int): String
