package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `BoxScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.styledWith` for a child's two-dimensional `align` and its `matchParentSize`.
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalBoxScope = compositionLocalOf<BoxScope?> { null }
