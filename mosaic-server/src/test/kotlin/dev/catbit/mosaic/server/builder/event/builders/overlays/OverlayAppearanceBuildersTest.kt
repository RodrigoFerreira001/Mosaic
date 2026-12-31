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
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class OverlayAppearanceBuildersTest {

    private inline fun <reified T> build(block: EventSchemaBuilderScope.() -> Unit) =
        EventSchemaBuilderScope().apply(block).build().single() as T

    @Test
    fun untouchedEventsHaveNoAppearance() = testCase {
        val results = whenever {
            listOf(
                build<DisplayDialogEventSchema> { DisplayDialog(trigger = EventTriggers.onClick(), dialogId = "d") { } }.appearance,
                build<DisplayBottomSheetEventSchema> { DisplayBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "b") { } }.appearance,
                build<DisplayModalBottomSheetEventSchema> { DisplayModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "m") { } }.appearance,
                build<DisplaySnackbarEventSchema> { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Hi") }.appearance
            )
        }

        then { assertEquals(listOf(null, null, null, null), results) }
    }

    @Test
    fun theAppearanceReachesEachEvent() = testCase {
        val dialog = given { dialogAppearance(shape = rectangleShape(), containerColor = color(themeColorPrimary()), tonalElevation = elevation(2)) }
        val sheet = given { sheetAppearance(scrimColor = color(themeColorPrimary()), maxWidth = 320, dragHandle = false) }

        val snack = whenever { snackbarAppearance(containerColor = color(themeColorPrimary()), shape = rectangleShape()) }

        then {
            assertEquals(dialog, build<DisplayDialogEventSchema> { DisplayDialog(trigger = EventTriggers.onClick(), dialogId = "d", appearance = dialog) { } }.appearance)
            assertEquals(sheet, build<DisplayBottomSheetEventSchema> { DisplayBottomSheet(trigger = EventTriggers.onClick(), bottomSheetId = "b", appearance = sheet) { } }.appearance)
            assertEquals(sheet, build<DisplayModalBottomSheetEventSchema> { DisplayModalBottomSheet(trigger = EventTriggers.onClick(), modalBottomSheetId = "m", appearance = sheet) { } }.appearance)
            assertEquals(snack, build<DisplaySnackbarEventSchema> { DisplaySnackbar(trigger = EventTriggers.onClick(), message = "Hi", appearance = snack) }.appearance)
            assertEquals(ShapeSchema.Rectangle, snack.shape)
        }
    }
}
