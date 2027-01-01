package dev.catbit.mosaic.client.data.data_sources.file_system

import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.Test

class StorageBackendWasmJsTest : StorageBackendContract() {

    @Test
    fun nothingIsRenamedSoThatTheMigrationCopiesInstead() = test {
        given { save("from", byteArrayOf(1, 2)) }

        val renamed = whenever { rename(path("from"), path("to")) }

        then {
            assertFalse(renamed)
            assertContentEquals(byteArrayOf(1, 2), read("from"))
            assertFalse(exists(path("to")))
        }
    }
}
