package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.test.testCase
import org.robolectric.RuntimeEnvironment
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.Test

class StorageLayoutAndroidTest : PlatformUiTest() {

    @Test
    fun filesAndDatabaseAreInTheDirectoriesTheSystemGivesTheAppAndNeverMigrate() = testCase {
        val app = given { RuntimeEnvironment.getApplication() }

        val layout = whenever { StorageLocations.ofPlatform() }

        then {
            assertEquals(List(2) { app.filesDir.path }, listOf(layout.filesRoot, layout.legacyRoot))
            assertEquals(List(2) { app.getDatabasePath("any").parent }, listOf(layout.databasesDir, layout.legacyDatabaseDir))
            assertFalse(layout.migrates)
        }
    }
}
