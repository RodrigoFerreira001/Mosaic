package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation

import dev.catbit.mosaic.core.data.schemas.event.EventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.navigation.NavigateEventSchema.PopUpTo
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlinx.serialization.PolymorphicSerializer
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.serialization.SerializationException

class NavigateEventTest {

    private fun navigate(
        destination: String,
        navigatorId: String = "nav",
        popUpTo: PopUpTo? = null,
        launchSingleTop: Boolean = true,
        data: Map<String, Any>? = null
    ) = NavigateEventSchema("go", EventTriggers.onClick(), outcomes().toPersistentList(), destination, navigatorId, popUpTo, launchSingleTop, data)

    @Test
    fun theDestinationIsPushedAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val nav = harness.navigator("a")

        harness.run(navigate("b"))

        assertEquals(listOf("a", "b"), nav.ids)
        assertEquals(null, nav.topData)
        assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
    }

    @Test
    fun aMapIncomingDataIsMergedUnderDataWithoutItsNulls() = eventTest { harness ->
        val nav = harness.navigator("a")

        harness.run(navigate("b", data = mapOf("id" to 7, "from" to "server")), data = mapOf("from" to "chain", "q" to "x", "gone" to null))

        assertEquals(mapOf<String, Any>("from" to "server", "q" to "x", "id" to 7), nav.topData)
    }

    @Test
    fun incomingDataThatIsNotAMapContributesNothing() = eventTest { harness ->
        val nav = harness.navigator("a")

        harness.run(navigate("b", data = mapOf("id" to 7)), data = "text")

        assertEquals(mapOf<String, Any>("id" to 7), nav.topData)
    }

    @Test
    fun aNullInTheDataSentByTheServerMakesTheEventFailToDecode() {
        val failure = assertFailsWith<SerializationException> {
            MosaicSerializer().json.decodeFromString(
                PolymorphicSerializer(EventSchema::class),
                """{"type":"Navigate","id":"go","trigger":{"type":"OnClick"},"destination":"b","navigatorId":"nav","data":{"id":7,"gone":null}}"""
            )
        }

        assertTrue("Unexpected null value" in failure.message.orEmpty(), failure.message)
    }

    @Test
    fun popUpToKeepsTheTargetOrRemovesItWhenInclusive() = eventTest { harness ->
        val kept = harness.navigator("a", "b", "c")
        harness.run(navigate("d", popUpTo = PopUpTo("b", inclusive = false)))
        assertEquals(listOf("a", "b", "d"), kept.ids)

        val removed = harness.navigator("a", "b", "c")
        harness.run(navigate("d", popUpTo = PopUpTo("b", inclusive = true)))
        assertEquals(listOf("a", "d"), removed.ids)
    }

    @Test
    fun aPopUpToTargetThatIsNotInTheStackPopsNothing() = eventTest { harness ->
        val nav = harness.navigator("a", "b")

        harness.run(navigate("d", popUpTo = PopUpTo("c", inclusive = true)))

        assertEquals(listOf("a", "b", "d"), nav.ids)
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun theScreenAlreadyOnTopIsNotPushedAgainAndItsDataStaysAsItWas() = eventTest { harness ->
        val nav = harness.navigator("a", "b")

        harness.run(navigate("b", data = mapOf("id" to 7)))

        assertEquals(listOf("a", "b"), nav.ids)
        assertEquals(null, nav.topData)
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun withoutSingleTopTheScreenOnTopIsPushedAgainWithItsOwnData() = eventTest { harness ->
        val nav = harness.navigator("a", "b", "c")
        val first = nav.backStack.last()

        harness.run(navigate("c", popUpTo = PopUpTo("b", inclusive = true), launchSingleTop = false, data = mapOf("id" to 7)))

        assertEquals(listOf("a", "c"), nav.ids)
        assertNotEquals(first.instanceId, nav.backStack.last().instanceId)
        assertEquals(mapOf<String, Any>("id" to 7), nav.topData)
        assertEquals(listOf("onSuccess"), harness.ran)
    }

    @Test
    fun withSingleTopPopUpToIsNotAppliedEither() = eventTest { harness ->
        val nav = harness.navigator("a", "b", "c")

        harness.run(navigate("c", popUpTo = PopUpTo("a", inclusive = false)))

        assertEquals(listOf("a", "b", "c"), nav.ids)
    }

    @Test
    fun aDestinationTheGraphDoesNotDeclareFailsWithoutDataAndIsLogged() = eventTest { harness ->
        val nav = harness.navigator("a")

        harness.run(navigate("z"))

        assertEquals(listOf("a"), nav.ids)
        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateEventRunner") && "Destination z is not declared by nav" in it, it) }
    }

    @Test
    fun aNavigatorNobodyRegisteredFailsWithoutDataAndIsLogged() = eventTest { harness ->
        harness.run(navigate("b", navigatorId = "ghost"))

        assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
        harness.screen.logger.errors.single().let { assertTrue(it.startsWith("NavigateEventRunner") && "No navigator registered under ghost" in it, it) }
    }
}
