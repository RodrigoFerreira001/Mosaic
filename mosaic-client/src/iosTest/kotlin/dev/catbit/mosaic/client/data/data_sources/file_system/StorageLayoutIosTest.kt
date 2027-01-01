package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.test.testCase
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask
import kotlin.test.assertEquals
import kotlin.test.Test

class StorageLayoutIosTest {

    @Test
    fun filesAndDatabasesHaveFoldersOfTheirOwnInTheDocumentsThatOnceHeldBoth() = testCase {
        val documents = given { NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).first() }

        val layout = whenever { StorageLocations.ofPlatform() }

        then {
            assertEquals(
                StorageLocations(
                    filesRoot = "$documents/files",
                    databasesDir = "$documents/databases",
                    legacyRoot = "$documents",
                    legacyDatabaseDir = "$documents",
                    migrates = true
                ),
                layout
            )
        }
    }
}
