package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.test.testCase
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.path
import kotlin.test.assertEquals
import kotlin.test.Test

class StorageLayoutJvmTest : PlatformUiTest() {

    @Test
    fun filesAndDatabasesHaveFoldersOfTheirOwnInTheAppDataAndTheOldDatabaseIsWhereTheAppStarted() = testCase {
        val appData = given { FileKit.filesDir.path }

        val layout = whenever { StorageLocations.ofPlatform() }

        then {
            assertEquals(
                StorageLocations(
                    filesRoot = "$appData/files",
                    databasesDir = "$appData/databases",
                    legacyRoot = appData,
                    legacyDatabaseDir = System.getProperty("user.dir"),
                    migrates = true
                ),
                layout
            )
        }
    }
}
