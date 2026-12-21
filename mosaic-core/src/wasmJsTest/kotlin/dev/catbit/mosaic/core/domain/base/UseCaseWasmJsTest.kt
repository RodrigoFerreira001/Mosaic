package dev.catbit.mosaic.core.domain.base

import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertSame
import dev.catbit.mosaic.core.domain.base.IO as mosaicIO

class UseCaseWasmJsTest {

    @Test
    fun theIoDispatcherIsUnconfinedInTheBrowser() {
        assertSame(kotlinx.coroutines.Dispatchers.Unconfined, Dispatchers.mosaicIO)
    }
}
