package dev.catbit.mosaic.core.data.schemas.event.events.file

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.serialization.serializer

class FileOutputTypeContractTest {

    @Test
    fun fileOutputTypeTravelsUnderItsWireNames() = Contract.assertEnumWire(
        serializer<FileOutputType>(),
        FileOutputType.entries,
        FileOutputType.ArrayOfBytes to "ArrayOfBytes",
        FileOutputType.FlowOfBytes to "FlowOfBytes",
        FileOutputType.PlatformFile to "PlatformFile",
        FileOutputType.MapObject to "MapObject",
        FileOutputType.Base64 to "Base64"
    )
}
