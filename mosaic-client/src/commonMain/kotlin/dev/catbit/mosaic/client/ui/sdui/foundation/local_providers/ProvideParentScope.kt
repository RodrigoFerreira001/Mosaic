package dev.catbit.mosaic.client.ui.sdui.foundation.local_providers

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlexBoxScope
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.GridScope
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

/**
 * Declares the direct parent of the tiles rendered in [content]: the scope passed here is the only one
 * they see, and every other one becomes `null`.
 *
 * `Modifier.styledWith` reads these scopes to resolve what only a direct parent can grant (`Weight`,
 * `Span`, `Flex`, `FillRow`, `align`, `matchParentSize`). A scope left over from a further ancestor
 * would attach layout data that the real parent ignores or, worse, misreads, so every renderer that
 * renders children goes through this function: a container passes its own scope, and one whose content
 * grants no scope (a pager page, a grid cell, a slot of a Material component) passes none.
 *
 * A custom container tile should render its children the same way.
 */
@Composable
fun ProvideParentScope(
    boxScope: BoxScope? = null,
    columnScope: ColumnScope? = null,
    rowScope: RowScope? = null,
    flowRowScope: FlowRowScope? = null,
    flexBoxScope: FlexBoxScope? = null,
    gridScope: GridScope? = null,
    lazyItemScope: LazyItemScope? = null,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalBoxScope provides boxScope,
        LocalColumnScope provides columnScope,
        LocalRowScope provides rowScope,
        LocalFlowRowScope provides flowRowScope,
        LocalFlexBoxScope provides flexBoxScope,
        LocalGridScope provides gridScope,
        LocalLazyItemScope provides lazyItemScope,
        content = content
    )
}
