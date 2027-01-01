package dev.catbit.mosaic.client.device

import android.view.WindowInsets
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import dev.catbit.mosaic.core.data.schemas.tile.placement.AlignmentSchema
import dev.catbit.mosaic.core.data.schemas.tile.placement.ArrangementSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.WindowInsetsSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.grouping.ColumnTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.inputs.TextFieldTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

@RunWith(AndroidJUnit4::class)
class InsetsDeviceTest {

    private val field = By.clazz("android.widget.EditText")

    /** A text field at the [arrangement] end of a column that leaves [insets] free. */
    private fun fieldIn(insets: WindowInsetsSchema, arrangement: ArrangementSchema.Vertical) = ColumnTileSchema(
        id = "column",
        tiles = persistentListOf(
            TextFieldTileSchema(
                id = "field",
                events = null,
                style = StyleSchema(SizeSchema(SizeSchema.Behavior.Horizontal.Fill(), SizeSchema.Behavior.Vertical.Wrap)),
                searchableTerms = null,
                visibility = TileSchema.Visibility.VISIBLE,
                value = "",
                enabled = true,
                leadingIcon = null,
                clickableLeadingIcon = false,
                trailingIcon = null,
                clickableTrailingIcon = false,
                prefixText = null,
                suffixText = null,
                placeholder = null,
                label = null,
                supportingText = null,
                minLines = 1,
                maxLines = 1,
                kind = TextFieldTileSchema.Kind.FILLED,
                state = TextFieldTileSchema.State.NORMAL,
                keyboardOptions = null,
                visualTransformation = null
            )
        ),
        events = null,
        style = StyleSchema.default().copy(windowInsets = insets),
        searchableTerms = null,
        filterChildrenByTerm = null,
        visibility = TileSchema.Visibility.VISIBLE,
        arrangement = arrangement,
        alignment = AlignmentSchema.Horizontal.Start
    )

    @Test
    fun theContentStartsWhereTheStatusBarEnds() =
        deviceScreenTest(tile = { fieldIn(WindowInsetsSchema.StatusBar, ArrangementSchema.Vertical.Top) }) {
            val top = whenever { find(field).visibleBounds.top }

            then {
                assertTrue(top > 0)
                assertEquals(covered(WindowInsets.Type.statusBars()).top, top)
            }
        }

    @Test
    fun theKeyboardPushesTheFieldItTypesInAboveItself() =
        deviceScreenTest(tile = { fieldIn(WindowInsetsSchema.Ime, ArrangementSchema.Vertical.Bottom) }) {
            val before = given { find(field).visibleBounds.bottom }

            whenever {
                tap(field)
                waitUntil { covered(WindowInsets.Type.ime()).bottom > 0 && find(field).visibleBounds.bottom < before }
                device.waitForIdle()
            }

            then { assertEquals(device.displayHeight - covered(WindowInsets.Type.ime()).bottom, find(field).visibleBounds.bottom) }
        }
}
