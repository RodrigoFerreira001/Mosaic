package dev.catbit.mosaic.client.data.data_sources.system

import android.content.ActivityNotFoundException
import android.content.Intent
import dev.catbit.mosaic.client.application.ActivityHolder
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.Test

class OpenExternalLinkAndroidTest : PlatformUiTest() {

    @AfterTest
    fun release() = ActivityHolder.release()

    @Test
    fun anyKindOfLinkIsViewedFromTheActivity() = coroutineTestCase {
        val activity = given { hostActivity().also(ActivityHolder::provideActivity) }

        forEachCase(listOf("https://example.test/page?x=1#top", "mailto:someone@example.test", "tel:123")) { link ->
            val intent = whenever {
                openExternalLink(link)
                shadowOf(activity).nextStartedActivity
            }

            then { assertEquals(Intent.ACTION_VIEW to link, intent.action to intent.dataString) }
        }
    }

    @Test
    fun aLinkNoAppOpensFails() = coroutineTestCase {
        given {
            ActivityHolder.provideActivity(hostActivity())
            shadowOf(RuntimeEnvironment.getApplication()).checkActivities(true)
        }

        val failure = whenever { failureOf { openExternalLink("nobody://here") } }

        then { assertIs<ActivityNotFoundException>(failure) }
    }
}
