package dev.catbit.mosaic.client.application

import android.app.Activity
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.test.failureOf
import dev.catbit.mosaic.test.testCase
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.Test

class ActivityHolderTest : PlatformUiTest() {

    @AfterTest
    fun release() = ActivityHolder.release()

    @Test
    fun theLastActivityProvidedIsTheOneGiven() = testCase {
        val (first, second) = given { hostActivity() to hostActivity() }

        val held = whenever {
            ActivityHolder.provideActivity(first)
            ActivityHolder.provideActivity(second)
            ActivityHolder.getActivity()
        }

        then { assertSame<Activity>(second, held) }
    }

    @Test
    fun withoutAnActivityItFailsSayingSo() = testCase {
        given {
            ActivityHolder.provideActivity(hostActivity())
            ActivityHolder.release()
        }

        val failure = whenever { failureOf { ActivityHolder.getActivity() } }

        then { assertEquals("ActivityHolder: Activity not provided", failure?.message) }
    }
}
