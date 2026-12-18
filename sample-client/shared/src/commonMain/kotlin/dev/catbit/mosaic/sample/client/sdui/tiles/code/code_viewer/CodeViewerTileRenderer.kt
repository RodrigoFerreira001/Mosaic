package dev.catbit.mosaic.sample.client.sdui.tiles.code.code_viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import mosaic.sample_client.shared.generated.resources.Res
import mosaic.sample_client.shared.generated.resources.source_code_pro_bold
import mosaic.sample_client.shared.generated.resources.source_code_pro_regular
import org.jetbrains.compose.resources.Font as ResourceFont
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import dev.catbit.mosaic.client.ui.modifiers.styledWith
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema

object CodeViewerTileRenderer : TileRenderer<CodeViewerTileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: CodeViewerTileSchema,
    ) {
        with(tileSchema) {
            val scheme = MaterialTheme.colorScheme
            val palette = remember(scheme) {
                CodePalette(
                    text = scheme.onSurface,
                    keyword = scheme.primary,
                    string = scheme.tertiary,
                    number = scheme.secondary,
                    comment = scheme.outline,
                    call = scheme.onSurface,
                    type = scheme.secondary,
                    punctuation = scheme.onSurfaceVariant,
                )
            }
            val highlighted = remember(code, language, palette) { highlight(code, language, palette) }
            val mono = FontFamily(
                ResourceFont(Res.font.source_code_pro_regular, FontWeight.Normal),
                ResourceFont(Res.font.source_code_pro_bold, FontWeight.Bold),
            )

            ZeroMinIntrinsicWidth(
                modifier = Modifier
                    .visible(isVisible())
                    .testTag(tileSchema.id)
                    .styledWith(style)
            ) {
                Column(modifier = Modifier.background(scheme.surfaceContainerHighest.copy(alpha = 0.6f))) {
                    title?.let { CodeViewerHeader(title = it, code = code) }
                    SelectionContainer {
                        Text(
                            text = highlighted,
                            style = TextStyle(fontFamily = mono, fontSize = 13.sp, lineHeight = 21.sp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            softWrap = false,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ZeroMinIntrinsicWidth(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(content = content, modifier = modifier, measurePolicy = ZeroMinIntrinsicWidthPolicy)
}

private object ZeroMinIntrinsicWidthPolicy : MeasurePolicy {
    override fun MeasureScope.measure(measurables: List<Measurable>, constraints: Constraints): MeasureResult {
        val placeable = measurables.single().measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    override fun IntrinsicMeasureScope.minIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int) = 0

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(measurables: List<IntrinsicMeasurable>, height: Int) =
        measurables.single().maxIntrinsicWidth(height)

    override fun IntrinsicMeasureScope.minIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int) =
        measurables.single().minIntrinsicHeight(width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(measurables: List<IntrinsicMeasurable>, width: Int) =
        measurables.single().maxIntrinsicHeight(width)
}

@Composable
private fun CodeViewerHeader(title: String, code: String) {
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    var copied by remember(code) { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = {
                scope.launch {
                    clipboard.setText(AnnotatedString(code))
                    copied = true
                    delay(COPIED_FEEDBACK_MILLIS)
                    copied = false
                }
            }
        ) {
            Text(text = if (copied) "Copied" else "Copy")
        }
    }
}

private const val COPIED_FEEDBACK_MILLIS = 1_600L
