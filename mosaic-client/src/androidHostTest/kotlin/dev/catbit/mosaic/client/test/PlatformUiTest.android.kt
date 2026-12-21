package dev.catbit.mosaic.client.test

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.manualFileKitCoreInitialization
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.GraphicsMode
import kotlin.test.BeforeTest

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
actual abstract class PlatformUiTest actual constructor() {

    // App Startup initializes FileKit Core in an app; Robolectric does not run it.
    @BeforeTest
    fun initializeFileKitCore() {
        FileKit.manualFileKitCoreInitialization(RuntimeEnvironment.getApplication())
    }
}
