package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.server.test.MosaicTestOptions
import dev.catbit.mosaic.server.test.mosaicTest
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import org.koin.dsl.module
import org.koin.mp.KoinPlatform

class ExposedDependenciesTest {

    @Test
    fun `a backend builds additionalKoinModule with Koin coming from mosaic-server-test`() = mosaicTest(
        checkoutServer(),
        options = MosaicTestOptions(additionalKoinModule = module { single { "from the test" } })
    ) {
        testCase(this) {
            whenever { start() }

            then { assertEquals("from the test", KoinPlatform.getKoin().get<String>()) }
        }
    }
}
