package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateClearingStackEventSchema
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class NavigateClearingStackEventTest {

    private fun clear(
        destination: String,
        navigatorId: String = "nav",
        launchSingleTop: Boolean = true,
        data: Map<String, Any>? = null
    ) = NavigateClearingStackEventSchema("clear", EventTriggers.onClick(), outcomes().toPersistentList(), destination, navigatorId, launchSingleTop, data)

    @Test
    fun theDestinationBecomesTheOnlyEntryAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b", "c") }

        whenever { harness.run(clear("d")) }

        then {
            assertEquals(listOf("d"), nav.ids)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun aMapIncomingDataIsMergedUnderDataWithoutItsNulls() = eventTest { harness ->
        val nav = given { harness.navigator("a") }

        whenever {
            harness.run(clear("d", data = mapOf("id" to 7, "from" to "server")), data = mapOf("from" to "chain", "q" to "x", "gone" to null))
        }

        then { assertEquals(mapOf<String, Any>("from" to "server", "q" to "x", "id" to 7), nav.topData) }
    }

    @Test
    fun incomingDataThatIsNotAMapContributesNothing() = eventTest { harness ->
        val nav = given { harness.navigator("a") }

        whenever { harness.run(clear("d"), data = 3) }

        then { assertEquals(null, nav.topData) }
    }

    @Test
    fun byDefaultClearingToTheScreenOnTopDoesNothingAtAllAndOnSuccessStillFires() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b") }
        val top = given { nav.backStack.last() }

        whenever { harness.run(clear("b", data = mapOf("id" to 7))) }

        then {
            assertEquals(listOf("a", "b"), nav.ids)
            assertEquals(top, nav.backStack.last())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun withoutSingleTopTheScreenOnTopIsReplacedByANewEntry() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b") }
        val top = given { nav.backStack.last() }

        whenever { harness.run(clear("b", launchSingleTop = false, data = mapOf("id" to 7))) }

        then {
            assertEquals(listOf("b"), nav.ids)
            assertNotEquals(top.instanceId, nav.backStack.last().instanceId)
            assertEquals(mapOf<String, Any>("id" to 7), nav.topData)
        }
    }

    @Test
    fun aDestinationTheGraphDoesNotDeclareFailsWithoutDataAndIsLogged() = eventTest { harness ->
        val nav = given { harness.navigator("a", "b") }

        whenever { harness.run(clear("z")) }

        then {
            assertEquals(listOf("a", "b"), nav.ids)
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateClearingStackEventRunner") && "Destination z is not declared by nav" in it, it) }
        }
    }

    @Test
    fun aNavigatorNobodyRegisteredFailsWithoutDataAndIsLogged() = eventTest { harness ->
        whenever { harness.run(clear("d", navigatorId = "ghost")) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateClearingStackEventRunner") && "No navigator registered under ghost" in it, it) }
        }
    }
}
