package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `RowScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()` for a child's horizontal `Weight` and by `Modifier.position()` for its vertical
 * `align`.
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalRowScope = compositionLocalOf<RowScope?> { null }