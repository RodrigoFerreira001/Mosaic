package dev.catbit.mosaic.core.domain.base

import kotlinx.coroutines.Dispatchers
import kotlin.test.Test
import kotlin.test.assertSame
import dev.catbit.mosaic.core.domain.base.IO as mosaicIO
import dev.catbit.mosaic.test.testCase

class UseCaseAndroidTest {

    @Test
    fun theIoDispatcherIsThePlatformIoPool() = testCase {
        val dispatcher = whenever { Dispatchers.mosaicIO }

        then { assertSame(kotlinx.coroutines.Dispatchers.IO, dispatcher) }
    }
}
