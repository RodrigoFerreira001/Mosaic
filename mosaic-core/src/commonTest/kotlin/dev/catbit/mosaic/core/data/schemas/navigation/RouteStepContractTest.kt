package dev.catbit.mosaic.core.data.schemas.navigation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentMapOf

class RouteStepContractTest {

    @Test
    fun routeStepTravelsWithEveryField() = Contract.assertRoundTrip(
        RouteStep.serializer(),
        RouteStep(
            screenId = "screenId",
            navigatorId = "navigatorId",
            arguments = persistentMapOf("key" to "value")
        ),
        "screenId", "navigatorId", "arguments"
    )

    @Test
    fun routeStepFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        RouteStep.serializer(),
        RouteStep(
            screenId = "screenId",
            navigatorId = "root",
            arguments = persistentMapOf()
        ),
        """{"screenId":"screenId"}"""
    )
}
