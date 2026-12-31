package dev.catbit.mosaic.client.ui.modifiers

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlexAlignSelf
import androidx.compose.foundation.layout.FlexBasis
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalColumnScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlexBoxScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalFlowRowScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalGridScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalLazyItemScope
import dev.catbit.mosaic.client.ui.sdui.foundation.local_providers.LocalRowScope
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema

/**
 * Converts a [SizeSchema] into a Compose sizing [Modifier] — the real implementation behind
 * `style.size()`, applied by `Modifier.styledWith` as one step of the fixed style-application order.
 * Width and height are resolved independently, each via its own `when` over `SizeSchema.Behavior`.
 *
 * The behaviors that depend on the tile's actual parent (`Weight`, `Span`, `Flex`, `FillRow`) all
 * follow the same pattern: read the matching `CompositionLocal`
 * (`LocalLazyItemScope`/`LocalRowScope`/`LocalColumnScope`/`LocalFlowRowScope`/`LocalGridScope`/
 * `LocalFlexBoxScope`), and if the direct parent doesn't grant it, silently fall
 * back to a bare `Modifier` — no error, no log, the sizing instruction is just ignored. `Weight`
 * checks `LocalLazyItemScope` **before** `LocalRowScope`/`LocalColumnScope`, so a weighted child
 * inside a `LazyColumn`/`LazyRow` gets `fillParentMaxWidth`/`Height` treatment rather than a plain
 * `Row`/`Column` `weight` — consistent with `LazyColumn`/`LazyRow` publishing `LazyItemScope` instead
 * of `ColumnScope`/`RowScope` to their children (see `tiles-catalog.md`'s `LazyColumn`/`LazyRow`
 * entries).
 *
 * A cell of a `Grid` that spans both columns and rows is the exception to resolving each axis on its own:
 * only the first `gridItem` of a chain counts, so the width's one carries both spans.
 *
 * @param size the schema to resolve.
 * @return a `Modifier` applying the resolved width and height behavior.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Modifier.size(size: SizeSchema): Modifier {

    return this
        .then {
            when (val width = size.width) {
                is SizeSchema.Behavior.Horizontal.Fill -> Modifier
                    .thenIfNotNull(width.max) { widthIn(max = it.dp) }.fillMaxWidth()

                SizeSchema.Behavior.Horizontal.Wrap -> Modifier.wrapContentWidth()

                is SizeSchema.Behavior.Horizontal.Fixed -> Modifier.width(width.value.dp)

                is SizeSchema.Behavior.Horizontal.Weight -> {
                    LocalLazyItemScope.current?.let { lazyItemScope ->
                        with(lazyItemScope) { fillParentMaxWidth(width.value) }
                    } ?: LocalFlowRowScope.current?.let { flowRowScope ->
                        with(flowRowScope) { Modifier.weight(width.value) }
                    } ?: LocalRowScope.current?.let { rowScope ->
                        with(rowScope) { Modifier.weight(width.value) }
                    } ?: Modifier
                }

                is SizeSchema.Behavior.Horizontal.Span -> {
                    LocalGridScope.current?.let { gridScope ->
                        with(gridScope) {
                            when (val height = size.height) {
                                is SizeSchema.Behavior.Vertical.Span -> gridItem(
                                    rowSpan = height.value,
                                    columnSpan = width.value
                                )

                                else -> gridItem(columnSpan = width.value)
                            }
                        }
                    } ?: Modifier
                }

                is SizeSchema.Behavior.Horizontal.Flex -> {
                    LocalFlexBoxScope.current?.let { flexBoxScope ->
                        with(flexBoxScope) {
                            flex {
                                with(width) {
                                    grow?.let { grow(it) }
                                    shrink?.let { shrink(it) }
                                    basis?.let {
                                        when (it) {
                                            is SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Auto -> basis(
                                                FlexBasis.Auto
                                            )

                                            is SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fixed -> basis(
                                                it.value.dp
                                            )

                                            is SizeSchema.Behavior.Horizontal.Flex.FlexBasis.Fraction -> basis(
                                                it.value
                                            )
                                        }
                                    }
                                    alignSelf?.let {
                                        alignSelf(
                                            when (it) {
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Auto -> FlexAlignSelf.Auto
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Start -> FlexAlignSelf.Start
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Center -> FlexAlignSelf.Center
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.End -> FlexAlignSelf.End
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Stretch -> FlexAlignSelf.Stretch
                                                SizeSchema.Behavior.Horizontal.Flex.FlexAlignSelf.Baseline -> FlexAlignSelf.Baseline
                                            }
                                        )
                                    }
                                    order?.let { order(it) }

                                }
                            }
                        }
                    } ?: Modifier
                }
            }
        }
        .then {
            when (val height = size.height) {
                is SizeSchema.Behavior.Vertical.Fill -> Modifier
                    .thenIfNotNull(height.max) { heightIn(max = it.dp) }.fillMaxHeight()

                is SizeSchema.Behavior.Vertical.Fixed -> Modifier.height(height.value.dp)

                SizeSchema.Behavior.Vertical.Wrap -> Modifier.wrapContentHeight()

                is SizeSchema.Behavior.Vertical.Weight -> {
                    LocalLazyItemScope.current?.let { lazyItemScope ->
                        with(lazyItemScope) { fillParentMaxHeight(height.value) }
                    } ?: LocalColumnScope.current?.let { columnScope ->
                        with(columnScope) { Modifier.weight(height.value) }
                    } ?: Modifier
                }

                is SizeSchema.Behavior.Vertical.Span -> {
                    LocalGridScope.current?.takeIf { size.width !is SizeSchema.Behavior.Horizontal.Span }?.let { gridScope ->
                        with(gridScope) {
                            gridItem(
                                rowSpan = height.value
                            )
                        }
                    } ?: Modifier
                }

                is SizeSchema.Behavior.Vertical.FillRow -> {
                    LocalFlowRowScope.current?.let { flowRowScope ->
                        with(flowRowScope) { Modifier.fillMaxRowHeight(height.fraction) }
                    } ?: Modifier
                }
            }
        }
}
