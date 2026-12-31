package dev.catbit.mosaic.core.data.responses.version

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals

class VersionResponseTest {

    private val json = MosaicSerializer().json

    @Test
    fun theVersionTravelsAsANumber() = testCase {
        val results = whenever {
            listOf(
                json.decodeFromString(VersionResponse.serializer(), """{"version":1766000000000}""").version,
                json.encodeToString(VersionResponse.serializer(), VersionResponse(7))
            )
        }

        then { assertEquals(listOf(1_766_000_000_000L, """{"version":7}"""), results) }
    }
}
