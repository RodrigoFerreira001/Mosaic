package dev.catbit.mosaic.server.builder.event

import dev.catbit.mosaic.core.data.schemas.event.events.screen.GetScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.screen.RefreshScreenEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.server.builder.event.builders.screen.GetScreen
import dev.catbit.mosaic.server.builder.event.builders.screen.RefreshScreen
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ScreenEventsNavigationDataBuilderTest {

    private fun build(block: EventSchemaBuilderScope.() -> Unit) = EventSchemaBuilderScope().apply(block).build().single()

    @Test
    fun `GetScreen sends every navigation argument by default`() = testCase {
        val event = whenever { build { GetScreen(trigger = EventTriggers.onDisplay()) } as GetScreenEventSchema }

        then {
            assertTrue(event.sendNavigationData)
            assertNull(event.navigationDataKeys)
        }
    }

    @Test
    fun `GetScreen can restrict the keys or send none`() = testCase {
        val restricted = given { build { GetScreen(trigger = EventTriggers.onDisplay(), navigationDataKeys = listOf("event")) } as GetScreenEventSchema }

        val none = whenever { build { GetScreen(trigger = EventTriggers.onDisplay(), sendNavigationData = false) } as GetScreenEventSchema }

        then {
            assertEquals(listOf("event"), restricted.navigationDataKeys)
            assertEquals(false, none.sendNavigationData)
        }
    }

    @Test
    fun `RefreshScreen carries the same parameters`() = testCase {
        val default = given { build { RefreshScreen(trigger = EventTriggers.onClick()) } as RefreshScreenEventSchema }

        val custom = whenever {
            build {
                RefreshScreen(trigger = EventTriggers.onClick(), sendNavigationData = false, navigationDataKeys = listOf("a"))
            } as RefreshScreenEventSchema
        }

        then {
            assertTrue(default.sendNavigationData)
            assertNull(default.navigationDataKeys)
            assertEquals(false, custom.sendNavigationData)
            assertEquals(listOf("a"), custom.navigationDataKeys)
        }
    }
}
