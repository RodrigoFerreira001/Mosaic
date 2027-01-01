package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.test.testCase
import kotlin.test.assertEquals
import kotlin.test.Test

class StorageLayoutWasmJsTest {

    @Test
    fun filesAndDatabasesHaveFoldersOfTheirOwnInTheRootThatOnceHeldBoth() = testCase {
        val layout = whenever { StorageLocations.ofPlatform() }

        then {
            assertEquals(
                StorageLocations(filesRoot = "files", databasesDir = "databases", legacyRoot = "", legacyDatabaseDir = "", migrates = true),
                layout
            )
        }
    }
}
