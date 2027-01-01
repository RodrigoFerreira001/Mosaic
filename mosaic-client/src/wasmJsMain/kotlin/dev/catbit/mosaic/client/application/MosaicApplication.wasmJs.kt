package dev.catbit.mosaic.client.application

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
internal actual fun PlatformWrapper(
    applicationId: String,
    content: @Composable (() -> Unit)
) {
    remember { keepSelectionInsideTheText() }
    content()
}

// Compose 1.13.0 mirrors the caret of a text field into a hidden element without checking that it fits the text already
// there. When a field changes what was typed (TimeInput, a search bar), the browser throws and the page goes down.
@JsFun("""() => {
    const original = Selection.prototype.setBaseAndExtent;
    if (original.mosaicGuard) return;
    const fit = (node, offset) => node ? Math.min(offset, node.nodeType === Node.TEXT_NODE ? node.data.length : node.childNodes.length) : offset;
    const guarded = function (anchorNode, anchorOffset, focusNode, focusOffset) {
        return original.call(this, anchorNode, fit(anchorNode, anchorOffset), focusNode, fit(focusNode, focusOffset));
    };
    guarded.mosaicGuard = true;
    Selection.prototype.setBaseAndExtent = guarded;
}""")
private external fun keepSelectionInsideTheText()
