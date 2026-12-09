package dev.catbit.mosaic.server.builder.event

import dev.catbit.mosaic.core.data.schemas.event.events.screen.GetScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.RefreshScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.screen.GetScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.RefreshScreen
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenEventsNavigationDataBuilderTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build().single()

    @Test
    fun `GetScreen sends every navigation argument by default`() {
        val event = build { GetScreen(trigger = EventTriggers.onDisplay()) } as GetScreenEventSchema

        assertTrue(event.sendNavigationData)
        assertNull(event.navigationDataKeys)
    }

    @Test
    fun `GetScreen can restrict the keys or send none`() {
        val restricted = build { GetScreen(trigger = EventTriggers.onDisplay(), navigationDataKeys = listOf("event")) } as GetScreenEventSchema
        val none = build { GetScreen(trigger = EventTriggers.onDisplay(), sendNavigationData = false) } as GetScreenEventSchema

        assertEquals(listOf("event"), restricted.navigationDataKeys)
        assertEquals(false, none.sendNavigationData)
    }

    @Test
    fun `RefreshScreen carries the same parameters`() {
        val default = build { RefreshScreen(trigger = EventTriggers.onClick()) } as RefreshScreenEventSchema
        val custom = build {
            RefreshScreen(trigger = EventTriggers.onClick(), sendNavigationData = false, navigationDataKeys = listOf("a"))
        } as RefreshScreenEventSchema

        assertTrue(default.sendNavigationData)
        assertNull(default.navigationDataKeys)
        assertEquals(false, custom.sendNavigationData)
        assertEquals(listOf("a"), custom.navigationDataKeys)
    }
}
