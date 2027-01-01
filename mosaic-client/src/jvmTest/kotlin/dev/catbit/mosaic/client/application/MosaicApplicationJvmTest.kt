package dev.catbit.mosaic.client.application

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.composeTestCase
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.path
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MosaicApplicationJvmTest : PlatformUiTest() {

    /** FileKit keeps its folders for the whole process and has no way to forget them. */
    @AfterTest
    fun forgetTheFolders() = listOf("_appId", "customFilesDir", "customCacheDir").forEach { name ->
        FileKit::class.java.getDeclaredField(name).apply { isAccessible = true }.set(FileKit, null)
    }

    @Test
    fun theFoldersTheHostChoseAreKept() = composeTestCase {
        val chosen = given { FileKit.filesDir.path }

        whenever { setContent { PlatformWrapper("app") { Text("content") } } }

        then {
            onNodeWithText("content").assertIsDisplayed()
            assertEquals(chosen, FileKit.filesDir.path)
        }
    }

    @Test
    fun withoutFoldersTheAppGetsTheOnesOfItsId() = composeTestCase {
        given { forgetTheFolders() }

        whenever { setContent { PlatformWrapper("dev.mosaic.folders") { Text("content") } } }

        then { assertTrue("dev.mosaic.folders" in FileKit.filesDir.path, FileKit.filesDir.path) }
    }
}
