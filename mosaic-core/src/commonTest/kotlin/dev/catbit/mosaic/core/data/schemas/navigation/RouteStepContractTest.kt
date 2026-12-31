package dev.catbit.mosaic.core.data.schemas.navigation

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentMapOf

class RouteStepContractTest {

    @Test
    fun routeStepTravelsWithEveryField() = testCase {
        val schema = given {
            RouteStep(
                screenId = "screenId",
                navigatorId = "navigatorId",
                arguments = persistentMapOf("key" to "value")
            )
        }

        val wire = whenever { Contract.roundTrip(RouteStep.serializer(), schema) }

        then {
            assertEquals(setOf("screenId", "navigatorId", "arguments"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun routeStepFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"screenId":"screenId"}""" }

        val decoded = whenever { Contract.decode(RouteStep.serializer(), payload) }

        then {
            assertEquals(
                RouteStep(
                    screenId = "screenId",
                    navigatorId = "root",
                    arguments = persistentMapOf()
                ),
                decoded
            )
        }
    }
}
