package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class ImageResizeOptionsContractTest {

    @Test
    fun imageResizeOptionsTravelsWithEveryField() = testCase {
        val schema = given {
            ImageResizeOptions(
                maxLongEdgePx = 8,
                downscaleOnly = false,
                maintainAspectRatio = false
            )
        }

        val wire = whenever { Contract.roundTrip(ImageResizeOptions.serializer(), schema) }

        then {
            assertEquals(setOf("maxLongEdgePx", "downscaleOnly", "maintainAspectRatio"), wire.keys)
            assertEquals(schema, wire.decoded)
        }
    }

    @Test
    fun imageResizeOptionsFillsTheFieldsAPayloadLeavesOut() = testCase {
        val payload = given { """{}""" }

        val decoded = whenever { Contract.decode(ImageResizeOptions.serializer(), payload) }

        then {
            assertEquals(
                ImageResizeOptions(
                    maxLongEdgePx = 2560,
                    downscaleOnly = true,
                    maintainAspectRatio = true
                ),
                decoded
            )
        }
    }
}
