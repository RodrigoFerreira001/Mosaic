package dev.catbit.mosaic.core.data.responses.version

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import kotlin.test.Test
import kotlin.test.assertEquals

class VersionResponseTest {

    private val json = MosaicSerializer().json

    @Test
    fun theVersionTravelsAsANumber() {
        assertEquals(1_766_000_000_000L, json.decodeFromString(VersionResponse.serializer(), """{"version":1766000000000}""").version)
        assertEquals("""{"version":7}""", json.encodeToString(VersionResponse.serializer(), VersionResponse(7)))
    }
}
