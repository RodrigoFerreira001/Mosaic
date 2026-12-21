package dev.catbit.mosaic.core.domain.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlin.test.Test
import kotlin.test.assertSame
import dev.catbit.mosaic.core.domain.base.IO as mosaicIO

class UseCaseIosTest {

    @Test
    fun theIoDispatcherIsThePlatformIoPool() {
        assertSame(Dispatchers.IO, Dispatchers.mosaicIO)
    }
}
