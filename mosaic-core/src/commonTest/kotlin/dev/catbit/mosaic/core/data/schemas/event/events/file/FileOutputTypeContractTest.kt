package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.test.Contract
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.serialization.serializer

class FileOutputTypeContractTest {

    @Test
    fun fileOutputTypeTravelsUnderItsWireNames() = testCase {
        val wire = whenever { Contract.enumWire(serializer<FileOutputType>(), FileOutputType.entries) }

        then {
            assertEquals(
                mapOf(
                    FileOutputType.ArrayOfBytes to "ArrayOfBytes",
                    FileOutputType.FlowOfBytes to "FlowOfBytes",
                    FileOutputType.PlatformFile to "PlatformFile",
                    FileOutputType.MapObject to "MapObject",
                    FileOutputType.Base64 to "Base64"
                ),
                wire.names
            )
            assertEquals(FileOutputType.entries, wire.decoded)
        }
    }
}
