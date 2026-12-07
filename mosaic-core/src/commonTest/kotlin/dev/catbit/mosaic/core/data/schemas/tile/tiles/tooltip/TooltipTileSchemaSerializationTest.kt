package dev.catbit.mosaic.core.data.schemas.tile.tiles.tooltip

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnTooltipDismissEventTrigger
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.ElevationSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.SizeSchema
import dev.catbit.mosaic.core.data.schemas.tile.style.StyleSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.core.triggers.BuiltInTriggerRegistry
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TooltipTileSchemaSerializationTest {

    private val serializer = MosaicSerializer()
    private val json = serializer.json

    private val style = StyleSchema(
        size = SizeSchema(SizeSchema.Behavior.Horizontal.Wrap, SizeSchema.Behavior.Vertical.Wrap)
    )

    private fun tooltip(full: Boolean) = TooltipTileSchema(
        id = "tip", events = null, style = style, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, tiles = persistentListOf(), text = "Hint",
        position = TooltipTileSchema.Position.ABOVE, spacing = null, showCaret = false, maxWidth = null,
        shape = null, contentColor = null, containerColor = null,
        tonalElevation = ElevationSchema.Dp(2).takeIf { full }, shadowElevation = ElevationSchema.Dp(4).takeIf { full },
        focusable = true.takeIf { full }, enableUserInput = false.takeIf { full }, hasAction = true.takeIf { full }
    )

    private fun enc(t: TooltipTileSchema) = json.encodeToString(TooltipTileSchema.serializer(), t)

    @Test
    fun anUntouchedTooltipEncodesNoneOfTheNewKeys() {
        listOf("tonalElevation", "shadowElevation", "focusable", "enableUserInput", "hasAction")
            .forEach { assertFalse(enc(tooltip(false)).contains("\"$it\""), it) }
    }

    @Test
    fun aTooltipWithEveryNewFieldRoundTrips() {
        assertEquals(tooltip(true), json.decodeFromString(TooltipTileSchema.serializer(), enc(tooltip(true))))
    }

    @Test
    fun aTooltipWrittenBeforeTheFieldsStillDecodes() {
        val before = """{"id":"t","style":{"size":{"width":{"type":"wrap"},"height":{"type":"wrap"}}},"visibility":"VISIBLE","tiles":[],"text":"Hint","position":"above","showCaret":true}"""

        val t = json.decodeFromString(TooltipTileSchema.serializer(), before)

        listOf(t.tonalElevation, t.shadowElevation, t.focusable, t.enableUserInput, t.hasAction).forEach { assertNull(it) }
    }

    @Test
    fun theDismissTriggerIsRegisteredAndListedForTheTooltip() {
        assertTrue("OnTooltipDismiss" in assertNotNull(BuiltInTriggerRegistry["Tooltip"]).fired.map { it.trigger })
        assertEquals(EventTriggers.onTooltipDismiss(), json.decodeFromString(OnTooltipDismissEventTrigger.serializer(), "{}"))
    }
}
