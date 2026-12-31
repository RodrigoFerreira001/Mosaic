package dev.catbit.mosaic.server.builder.style

import dev.catbit.mosaic.core.data.schemas.color.ColorSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.DialogAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ShapeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SheetAppearanceSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SnackbarAppearanceSchema

/**
 * Builds the appearance of a dialog shown by `DisplayDialog`. A parameter left `null` keeps the current look.
 *
 * @param shape Shape of the dialog's surface, any shape schema.
 * @param containerColor Color of the surface.
 * @param contentColor Color of the surface's content.
 * @param tonalElevation Tonal elevation of the surface built with `elevation(...)`.
 */
fun dialogAppearance(
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null
) = DialogAppearanceSchema(shape, containerColor, contentColor, tonalElevation)

/**
 * Builds the appearance of a sheet shown by `DisplayBottomSheet` or `DisplayModalBottomSheet`. A parameter left
 * `null` keeps the current look.
 *
 * @param shape Shape of the sheet, any shape schema.
 * @param containerColor Color of the sheet.
 * @param contentColor Color of the sheet's content.
 * @param tonalElevation Tonal elevation of the sheet built with `elevation(...)`.
 * @param scrimColor Color of the area behind the sheet; only the modal sheet has one.
 * @param maxWidth Maximum width of the sheet, in dp.
 * @param dragHandle `true` always draws the drag handle, `false` draws neither the handle nor its spacer, `null`
 * keeps the rule (the handle when the sheet is cancellable, a spacer otherwise).
 */
fun sheetAppearance(
    shape: ShapeSchema? = null,
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    tonalElevation: ElevationSchema? = null,
    scrimColor: ColorSchema? = null,
    maxWidth: Int? = null,
    dragHandle: Boolean? = null
) = SheetAppearanceSchema(shape, containerColor, contentColor, tonalElevation, scrimColor, maxWidth, dragHandle)

/**
 * Builds the appearance of a snackbar shown by `DisplaySnackbar`. A parameter left `null` keeps the Material 3 default.
 *
 * @param containerColor Color of the snackbar.
 * @param contentColor Color of the message.
 * @param actionContentColor Color of the text of the action button.
 * @param dismissActionContentColor Color of Material's close button, which the snackbar of `DisplaySnackbar` does not have; it changes nothing on screen.
 * @param shape Shape of the snackbar, any shape schema.
 */
fun snackbarAppearance(
    containerColor: ColorSchema? = null,
    contentColor: ColorSchema? = null,
    actionContentColor: ColorSchema? = null,
    dismissActionContentColor: ColorSchema? = null,
    shape: ShapeSchema? = null
) = SnackbarAppearanceSchema(containerColor, contentColor, actionContentColor, dismissActionContentColor, shape)
