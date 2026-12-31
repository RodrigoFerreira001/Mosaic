package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateUpEventSchema
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NavigateUpEventTest {

    private fun up(navigatorId: String = "nav") = NavigateUpEventSchema("up", EventTriggers.onClick(), outcomes().toPersistentList(), navigatorId)

    @Test
    fun theTopEntryIsPoppedAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b", "c") }

        whenever { harness.run(up(), data = "ignored") }

        then {
            assertEquals(listOf("a", "b"), nav.ids)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun theLastEntryIsNeverPoppedAndOnFailureFiresWithoutData() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b") }

        whenever { harness.run(up(), up()) }

        then {
            assertEquals(listOf("a"), nav.ids)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null, "onFailure" to null), harness.received)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateUpEventRunner") && "Nothing to go back to on nav" in it, it) }
        }
    }

    @Test
    fun aNavigatorNobodyRegisteredFailsWithoutDataAndIsLogged() = eventTest { harness ->
        whenever { harness.run(up("ghost")) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateUpEventRunner") && "No navigator registered under ghost" in it, it) }
        }
    }
}
