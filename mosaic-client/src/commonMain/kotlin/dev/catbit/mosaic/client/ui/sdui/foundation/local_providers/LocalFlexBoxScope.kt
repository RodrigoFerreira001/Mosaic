package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.FlexBoxScope
import androidx.compose.runtime.compositionLocalOf

/**
 * The Compose `FlexBoxScope` of the tile's direct parent, or `null` when the direct parent grants none —
 * read by `Modifier.size()` for a child's `Flex` (grow, shrink, basis, align-self, order).
 * Set through [ProvideParentScope], which clears every other scope, so it never reaches a grandchild.
 */
val LocalFlexBoxScope = compositionLocalOf<FlexBoxScope?> { null }
