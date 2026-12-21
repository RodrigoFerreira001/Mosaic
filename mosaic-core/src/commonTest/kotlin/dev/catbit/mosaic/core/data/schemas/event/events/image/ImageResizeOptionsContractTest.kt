package dev.catbit.mosaic.core.data.schemas.event.events.image

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class ImageResizeOptionsContractTest {

    @Test
    fun imageResizeOptionsTravelsWithEveryField() = Contract.assertRoundTrip(
        ImageResizeOptions.serializer(),
        ImageResizeOptions(
            maxLongEdgePx = 8,
            downscaleOnly = false,
            maintainAspectRatio = false
        ),
        "maxLongEdgePx", "downscaleOnly", "maintainAspectRatio"
    )

    @Test
    fun imageResizeOptionsFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        ImageResizeOptions.serializer(),
        ImageResizeOptions(
            maxLongEdgePx = 2560,
            downscaleOnly = true,
            maintainAspectRatio = true
        ),
        """{}"""
    )
}
