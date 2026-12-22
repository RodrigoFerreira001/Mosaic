package dev.catbit.mosaic.client.test

import io.github.vinceglb.filekit.FileKit
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

actual abstract class PlatformUiTest actual constructor() {

    private lateinit var storage: File

    // A desktop app calls FileKit.init with its id, which points it at the user's own app data.
    @BeforeTest
    fun initializeFileKitInATemporaryDirectory() {
        storage = Files.createTempDirectory("mosaic-test").toFile()
        FileKit.init(filesDir = File(storage, "app"), cacheDir = File(storage, "cache"))
    }

    @AfterTest
    fun deleteTheTemporaryDirectory() {
        storage.deleteRecursively()
    }
}
