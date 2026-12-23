package dev.catbit.mosaic.client.test

import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

@OptIn(ExperimentalCoroutinesApi::class)
actual abstract class PlatformUiTest actual constructor() {

    // In an app taps and events share the main thread, so an event runs within the tap that fires it. Here the test
    // is on a thread of its own, and an event sent to the AWT thread would race with it.
    @BeforeTest
    fun runEventsWithinTheInteractionThatFiresThem() = Dispatchers.setMain(Dispatchers.Unconfined)

    @AfterTest
    fun runEventsOnThePlatformMainThreadAgain() = Dispatchers.resetMain()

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
