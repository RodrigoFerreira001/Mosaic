package dev.catbit.mosaic.client.ui.composables

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import dev.catbit.material_symbols.MaterialSymbolFontsConfig
import dev.catbit.material_symbols.MaterialSymbolsRenderingScope
import dev.catbit.mosaic.client.ui.composables.icon.Icon
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class IconLayoutTest : PlatformUiTest() {

    @Test
    fun anIconWithASizeOccupiesExactlyThatSquare() = composeTestCase {
        given {
            setContent {
                MaterialTheme {
                    MaterialSymbolsRenderingScope(MaterialSymbolFontsConfig()) {
                        Icon(schema = IconSchema(name = "add", size = 18), modifier = Modifier.testTag("icon"))
                    }
                }
            }
        }

        val bounds = whenever { onNodeWithTag("icon").getUnclippedBoundsInRoot() }

        then {
            assertEquals(18.dp, bounds.right - bounds.left)
            assertEquals(18.dp, bounds.bottom - bounds.top)
        }
    }
}
