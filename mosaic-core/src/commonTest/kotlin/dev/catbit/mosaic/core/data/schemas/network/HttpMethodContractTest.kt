package dev.catbit.mosaic.core.data.schemas.network

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.Serializable

class HttpMethodContractTest {

    @Test
    fun httpMethodTravelsUnderItsWireNames() = Contract.assertEnumWire(
        HttpMethodWire.serializer(),
        ::HttpMethodWire,
        HttpMethodWire::value,
        HttpMethod.entries,
        HttpMethod.GET to "GET",
        HttpMethod.POST to "POST",
        HttpMethod.PUT to "PUT",
        HttpMethod.DELETE to "DELETE",
        HttpMethod.PATCH to "PATCH",
        HttpMethod.HEAD to "HEAD",
        HttpMethod.OPTIONS to "OPTIONS",
        HttpMethod.TRACE to "TRACE",
        HttpMethod.QUERY to "QUERY"
    )

    @Serializable
    private class HttpMethodWire(val value: HttpMethod)
}
