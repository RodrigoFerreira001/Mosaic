package dev.catbit.mosaic.core.domain.base

import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertSame
import dev.catbit.mosaic.core.domain.base.IO as mosaicIO

class UseCaseJvmTest {

    @Test
    fun theIoDispatcherIsThePlatformIoPool() {
        assertSame(kotlinx.coroutines.Dispatchers.IO, Dispatchers.mosaicIO)
    }
}
