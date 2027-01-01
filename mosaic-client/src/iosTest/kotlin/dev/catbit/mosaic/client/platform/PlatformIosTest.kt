package dev.catbit.mosaic.client.platform

import dev.catbit.mosaic.test.testCase
import platform.Foundation.NSProcessInfo
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.Test

/** The simulator tells the process which device it stands for, apart from what UIKit answers. */
class PlatformIosTest {

    private val simulator = NSProcessInfo.processInfo.environment

    @Test
    fun theSystemAndTheDeviceAreTheOnesOfTheSimulator() = testCase {
        val shown = whenever { listOf(Platform.name, Platform.device, Platform.osVersion) }

        then {
            val model = simulator["SIMULATOR_MODEL_IDENTIFIER"].toString().takeWhile { it.isLetter() }
            assertEquals(listOf("iOS", model, simulator["SIMULATOR_RUNTIME_VERSION"].toString()), shown)
            assertEquals(emptyMap(), Platform.extraInfo)
        }
    }

    @Test
    fun theLanguageTheTimezoneAndDarkModeHaveTheShapeTheServerReads() = testCase {
        val shown = whenever { listOf(Platform.locale, Platform.timezone, Platform.darkMode) }

        then {
            val shapes = listOf("[a-z]{2,3}(-[A-Z0-9]{2,3})?", "(Z|[+-]\\d{2}:\\d{2})\\|[A-Za-z_/+-]+\\d*", "true|false")
            shown.zip(shapes).forEach { (value, shape) -> assertTrue(Regex(shape).matches(value), value) }
        }
    }
}
