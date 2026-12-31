package dev.catbit.mosaic.core.data.schemas.network

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.Serializable

class HttpMethodContractTest {

    @Test
    fun httpMethodTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(HttpMethodWire.serializer(), ::HttpMethodWire, HttpMethodWire::value, HttpMethod.entries) }

        then {
            assertEquals(
                mapOf(
                    HttpMethod.GET to "GET",
                    HttpMethod.POST to "POST",
                    HttpMethod.PUT to "PUT",
                    HttpMethod.DELETE to "DELETE",
                    HttpMethod.PATCH to "PATCH",
                    HttpMethod.HEAD to "HEAD",
                    HttpMethod.OPTIONS to "OPTIONS",
                    HttpMethod.TRACE to "TRACE",
                    HttpMethod.QUERY to "QUERY"
                ),
                wire.names
            )
            assertEquals(HttpMethod.entries, wire.decoded)
        }
    }

    @Serializable
    private class HttpMethodWire(val value: HttpMethod)
}
