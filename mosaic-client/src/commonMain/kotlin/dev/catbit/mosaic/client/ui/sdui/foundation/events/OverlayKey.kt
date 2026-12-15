package dev.catbit.mosaic.client.ui.sdui.foundation.events

enum class OverlayKind { BOTTOM_SHEET, MODAL_BOTTOM_SHEET, DIALOG }

data class OverlayKey(val kind: OverlayKind, val id: String)
