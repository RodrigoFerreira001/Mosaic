package dev.catbit.mosaic.client.platform

import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.platformTestModule
import dev.catbit.mosaic.test.testCase
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.robolectric.annotation.Config
import java.util.TimeZone
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.BeforeTest
import kotlin.test.Test

class PlatformAndroidTest : PlatformUiTest() {

    private val zone = TimeZone.getDefault()

    @BeforeTest
    fun provideTheContext() {
        startKoin { modules(platformTestModule) }
    }

    @AfterTest
    fun restoreTheSystem() {
        TimeZone.setDefault(zone)
        stopKoin()
    }

    @Test
    fun theSystemIsNamedWithItsVersionAndTheDeviceWithItsMakerAndModel() = testCase {
        val system = whenever { listOf(Platform.name, Platform.osVersion, Platform.device) }

        then {
            assertEquals(listOf("Android", "16", "robolectric robolectric"), system)
            assertEquals(emptyMap(), Platform.extraInfo)
        }
    }

    @Test
    @Config(qualifiers = "pt-rBR-w400dp-h800dp-night-xhdpi")
    fun theScreenTheLanguageAndDarkModeComeFromTheConfiguration() = testCase {
        val shown = whenever { listOf(Platform.screenSize, Platform.screenDensity, Platform.locale, Platform.darkMode) }

        then { assertEquals(listOf("800x1600", "2.0", "pt-BR", "true"), shown) }
    }

    @Test
    @Config(qualifiers = "en-rUS-w320dp-h480dp-notnight-mdpi")
    fun aLightPhoneIsNotInDarkMode() = testCase {
        val shown = whenever { listOf(Platform.screenSize, Platform.screenDensity, Platform.locale, Platform.darkMode) }

        then { assertEquals(listOf("320x480", "1.0", "en-US", "false"), shown) }
    }

    @Test
    fun theTimezoneCarriesItsOffsetAndName() = testCase {
        given { TimeZone.setDefault(TimeZone.getTimeZone("Asia/Kolkata")) }

        val timezone = whenever { Platform.timezone }

        then { assertEquals("+05:30|Asia/Kolkata", timezone) }
    }
}
