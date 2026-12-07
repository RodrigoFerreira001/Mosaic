package dev.catbit.mosaic.server.builder.event.builders.overlays

import dev.catbit.mosaic.core.data.schemas.event.events.overlays.bottom_sheet.DisplayBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.dialog.DisplayDialogEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.modal_bottom_sheet.DisplayModalBottomSheetEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.overlays.snackbar.DisplaySnackbarEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorPrimary
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.event.builders.overlays.bottom_sheet.DisplayBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.dialog.DisplayDialog
import dev.catbit.mosaic.server.builder.event.builders.overlays.modal_bottom_sheet.DisplayModalBottomSheet
import dev.catbit.mosaic.server.builder.event.builders.overlays.snackbar.DisplaySnackbar
import dev.catbit.mosaic.server.builder.style.dialogAppearance
import dev.catbit.mosaic.server.builder.style.elevation
import dev.catbit.mosaic.server.builder.style.rectangleShape
import dev.catbit.mosaic.server.builder.style.sheetAppearance
import dev.catbit.mosaic.server.builder.style.snackbarAppearance
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class OverlayAppearanceBuildersTest {

    private inline fun <reified T> build(block: EventSchemaBuilderScope.() -> Unit) =
        EventSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedEventsHaveNoAppearance() {
        assertNull(build<DisplayDialogEventSchema> { DisplayDialog(trigger = EventTriggers.onClick(), dialogId = "d") { } }.appearance)
        assertNull(build<DisplayBottomSheetEventSchema> { DisplayBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "b") { } }.appearance)
        assertNull(build<DisplayModalBottomSheetEventSchema> { DisplayModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "m") { } }.appearance)
        assertNull(build<DisplaySnackbarEventSchema> { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Hi") }.appearance)
    }

    @Test
    fun theAppearanceReachesEachEvent() {
        val dialog = dialogAppearance(shape = rectangleShape(), containerColor = color(themeColorPrimary()), tonalElevation = elevation(2))
        val sheet = sheetAppearance(scrimColor = color(themeColorPrimary()), maxWidth = 320, dragHandle = false)
        val snack = snackbarAppearance(containerColor = color(themeColorPrimary()), shape = rectangleShape())

        assertEquals(dialog, build<DisplayDialogEventSchema> { DisplayDialog(trigger = EventTriggers.onClick(), dialogId = "d", appearance = dialog) { } }.appearance)
        assertEquals(sheet, build<DisplayBottomSheetEventSchema> { DisplayBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "b", appearance = sheet) { } }.appearance)
        assertEquals(sheet, build<DisplayModalBottomSheetEventSchema> { DisplayModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "m", appearance = sheet) { } }.appearance)
        assertEquals(snack, build<DisplaySnackbarEventSchema> { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Hi", appearance = snack) }.appearance)
        assertEquals(ShapeSchema.Rectangle, snack.shape)
    }
}
