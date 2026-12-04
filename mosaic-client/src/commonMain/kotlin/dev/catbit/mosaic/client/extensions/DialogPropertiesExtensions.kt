package dev.catbit.mosaic.client.extensions

import androidx.compose.ui.window.DialogProperties

/**
 * Builds the [DialogProperties] of the date and time picker dialogs: an absent dismiss flag is `true`, the
 * default of [DialogProperties], and the width is never the platform default so the picker keeps its own
 * size.
 */
internal fun dialogProperties(
    dismissOnBackPress: Boolean?,
    dismissOnClickOutside: Boolean?
) = DialogProperties(
    dismissOnBackPress = dismissOnBackPress ?: true,
    dismissOnClickOutside = dismissOnClickOutside ?: true,
    usePlatformDefaultWidth = false
)
