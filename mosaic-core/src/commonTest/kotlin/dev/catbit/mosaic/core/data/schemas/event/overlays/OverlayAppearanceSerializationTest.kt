package dev.catbit.mosaic.core.data.schemas.event.overlays

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DisplayBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DisplayModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class OverlayAppearanceSerializationTest {

    private val json = MosaicSerializer().json
    private val hex = ColorSchema.Hex("#112233")

    private val dialogAppearance = DialogAppearanceSchema(ShapeSchema.Rectangle, hex, hex, ElevationSchema.Dp(2))
    private val sheetAppearance = SheetAppearanceSchema(ShapeSchema.Rectangle, hex, hex, ElevationSchema.Dp(2), hex, 320, false)
    private val snackbarAppearance = SnackbarAppearanceSchema(hex, hex, hex, hex, ShapeSchema.Rectangle)

    private fun dialog(a: DialogAppearanceSchema?) = DisplayDialogEventSchema("d", EventTriggers.onClick(), null, "dlg", persistentListOf(), true, true, a)
    private fun sheet(a: SheetAppearanceSchema?) = DisplayBottomSheetEventSchema("b", EventTriggers.onClick(), null, "sh", persistentListOf(), true, false, false, a)
    private fun modal(a: SheetAppearanceSchema?) = DisplayModalBottomSheetEventSchema("m", EventTriggers.onClick(), null, "ms", persistentListOf(), true, false, false, a)
    private fun snackbar(a: SnackbarAppearanceSchema?) = DisplaySnackbarEventSchema("s", EventTriggers.onClick(), null, "Hi", appearance = a)

    @Test
    fun untouchedEventsEncodeNoAppearanceKey() = testCase {
        forEachCase(listOf(
            json.encodeToString(DisplayDialogEventSchema.serializer(), dialog(null)),
            json.encodeToString(DisplayBottomSheetEventSchema.serializer(), sheet(null)),
            json.encodeToString(DisplayModalBottomSheetEventSchema.serializer(), modal(null)),
            json.encodeToString(DisplaySnackbarEventSchema.serializer(), snackbar(null))
        )) { case ->
            val result = whenever { case.contains("\"appearance\"") }

            then { assertFalse(result, case) }
        }
    }

    @Test
    fun everyEventRoundTripsWithItsAppearance() = testCase {
        val d = given { dialog(dialogAppearance) }
        val s = given { sheet(sheetAppearance) }
        val m = given { modal(sheetAppearance) }

        val sn = given { snackbar(snackbarAppearance) }

        val results = whenever {
            listOf(
                json.decodeFromString(DisplayDialogEventSchema.serializer(), json.encodeToString(DisplayDialogEventSchema.serializer(), d)),
                json.decodeFromString(DisplayBottomSheetEventSchema.serializer(), json.encodeToString(DisplayBottomSheetEventSchema.serializer(), s)),
                json.decodeFromString(DisplayModalBottomSheetEventSchema.serializer(), json.encodeToString(DisplayModalBottomSheetEventSchema.serializer(), m)),
                json.decodeFromString(DisplaySnackbarEventSchema.serializer(), json.encodeToString(DisplaySnackbarEventSchema.serializer(), sn))
            )
        }

        then { assertEquals(listOf(d, s, m, sn), results) }
    }

    @Test
    fun anEmptyAppearanceEncodesAsAnEmptyObject() = testCase {
        val results = whenever {
            listOf(
                json.encodeToString(DialogAppearanceSchema.serializer(), DialogAppearanceSchema()),
                json.encodeToString(SheetAppearanceSchema.serializer(), SheetAppearanceSchema()),
                json.encodeToString(SnackbarAppearanceSchema.serializer(), SnackbarAppearanceSchema())
            )
        }

        then { assertEquals(listOf("{}", "{}", "{}"), results) }
    }

    @Test
    fun eventsWrittenBeforeTheFieldDecodeWithNoAppearance() = testCase {
        val snack = whenever { json.decodeFromString(DisplaySnackbarEventSchema.serializer(), """{"id":"s","trigger":{"type":"OnClick"},"message":"Hi"}""") }

        then { assertNull(snack.appearance) }
    }
}
