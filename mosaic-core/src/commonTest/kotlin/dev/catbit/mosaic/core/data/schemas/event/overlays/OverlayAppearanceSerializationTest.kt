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
    fun untouchedEventsEncodeNoAppearanceKey() {
        listOf(
            json.encodeToString(DisplayDialogEventSchema.serializer(), dialog(null)),
            json.encodeToString(DisplayBottomSheetEventSchema.serializer(), sheet(null)),
            json.encodeToString(DisplayModalBottomSheetEventSchema.serializer(), modal(null)),
            json.encodeToString(DisplaySnackbarEventSchema.serializer(), snackbar(null))
        ).forEach { assertFalse(it.contains("\"appearance\""), it) }
    }

    @Test
    fun everyEventRoundTripsWithItsAppearance() {
        val d = dialog(dialogAppearance); val s = sheet(sheetAppearance); val m = modal(sheetAppearance); val sn = snackbar(snackbarAppearance)

        assertEquals(d, json.decodeFromString(DisplayDialogEventSchema.serializer(), json.encodeToString(DisplayDialogEventSchema.serializer(), d)))
        assertEquals(s, json.decodeFromString(DisplayBottomSheetEventSchema.serializer(), json.encodeToString(DisplayBottomSheetEventSchema.serializer(), s)))
        assertEquals(m, json.decodeFromString(DisplayModalBottomSheetEventSchema.serializer(), json.encodeToString(DisplayModalBottomSheetEventSchema.serializer(), m)))
        assertEquals(sn, json.decodeFromString(DisplaySnackbarEventSchema.serializer(), json.encodeToString(DisplaySnackbarEventSchema.serializer(), sn)))
    }

    @Test
    fun anEmptyAppearanceEncodesAsAnEmptyObject() {
        assertEquals("{}", json.encodeToString(DialogAppearanceSchema.serializer(), DialogAppearanceSchema()))
        assertEquals("{}", json.encodeToString(SheetAppearanceSchema.serializer(), SheetAppearanceSchema()))
        assertEquals("{}", json.encodeToString(SnackbarAppearanceSchema.serializer(), SnackbarAppearanceSchema()))
    }

    @Test
    fun eventsWrittenBeforeTheFieldDecodeWithNoAppearance() {
        val snack = json.decodeFromString(DisplaySnackbarEventSchema.serializer(), """{"id":"s","trigger":{"type":"OnClick"},"message":"Hi"}""")

        assertNull(snack.appearance)
    }
}
