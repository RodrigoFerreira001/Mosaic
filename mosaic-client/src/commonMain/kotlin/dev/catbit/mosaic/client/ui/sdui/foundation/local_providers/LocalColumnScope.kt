package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `ColumnScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()` for a child's vertical `Weight` and by `Modifier.position()` for its horizontal
 * `align`.
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalColumnScope = compositionLocalOf<ColumnScope?> { null }