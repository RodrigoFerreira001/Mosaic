package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `LazyItemScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()`, for which a `Weight` in an item of a lazy list is a fraction of the list
 * (`fillParentMaxWidth`/`fillParentMaxHeight`).
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalLazyItemScope = compositionLocalOf<LazyItemScope?> { null }