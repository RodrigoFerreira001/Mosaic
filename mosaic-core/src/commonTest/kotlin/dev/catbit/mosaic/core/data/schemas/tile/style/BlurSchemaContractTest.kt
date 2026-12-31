package dev.catbit.mosaic.core.data.schemas.tile.style

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.collections.immutable.persistentListOf

class BlurSchemaContractTest {

    @Test
    fun blurSchemaTravelsWithEveryField() = testCase {
        val schema = given {
            BlurSchema(
                radius = BlurRadiusSchema.HorizontalGradient(
                    stops = persistentListOf(BlurStopSchema(
                        fraction = 0.25f,
                        radius = 7
                    ))
                ),
                edgeTreatment = BlurEdgeTreatmentSchema.Rectangle
            )
        }

        val wire = whenever { Contract.roundTrip(BlurSchema.serializer(), schema) }

        then {
            assertEquals(setOf("radius", "edgeTreatment"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun blurSchemaFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{"radius":{"type":"horizontal_gradient","stops":[{"fraction":0.5,"radius":9}]}}""" }

        val decoded = whenever { Contract.decode(BlurSchema.serializer(), payload) }

        then {
            assertEquals(
                BlurSchema(
                    radius = BlurRadiusSchema.HorizontalGradient(
                        stops = persistentListOf(BlurStopSchema(
                            fraction = 0.5f,
                            radius = 9
                        ))
                    ),
                    edgeTreatment = null
                ),
                decoded
            )
        }
    }
}
