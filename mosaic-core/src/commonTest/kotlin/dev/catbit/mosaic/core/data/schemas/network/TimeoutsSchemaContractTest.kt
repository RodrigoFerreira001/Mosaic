package dev.catbit.mosaic.core.data.schemas.network

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test

class TimeoutsSchemaContractTest {

    @Test
    fun timeoutsSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        TimeoutsSchema.serializer(),
        TimeoutsSchema(
            requestTimeoutMillis = 8L,
            connectTimeoutMillis = 9L,
            socketTimeoutMillis = 10L
        ),
        "requestTimeoutMillis", "connectTimeoutMillis", "socketTimeoutMillis"
    )

    @Test
    fun timeoutsSchemaFillsTheFieldsAPayloadLeavesOut() = Contract.assertDecodes(
        TimeoutsSchema.serializer(),
        TimeoutsSchema(
            requestTimeoutMillis = null,
            connectTimeoutMillis = null,
            socketTimeoutMillis = null
        ),
        """{}"""
    )
}
