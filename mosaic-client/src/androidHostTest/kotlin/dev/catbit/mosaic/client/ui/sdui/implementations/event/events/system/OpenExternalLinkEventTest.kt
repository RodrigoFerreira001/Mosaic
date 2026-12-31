package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.system

import android.app.Activity
import android.content.Intent
import dev.catbit.mosaic.client.application.ActivityHolder
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.events.system.OpenExternalLinkEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import org.robolectric.Robolectric
import org.robolectric.Shadows.shadowOf
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class OpenExternalLinkEventTest : PlatformUiTest() {

    private fun open(url: String) = OpenExternalLinkEventSchema("open", EventTriggers.onClick(), outcomes().toPersistentList(), url)

    @AfterTest
    fun releaseTheActivity() = ActivityHolder.release()

    @Test
    fun theUrlIsHandedToThePlatformAsAViewIntentAndOnSuccessFiresWithoutData() = eventTest { harness ->
        val activity = given { Robolectric.buildActivity(Activity::class.java).setup().get() }

        given {
            ActivityHolder.provideActivity(activity)
            harness.run(open("https://example.test/page?x=1"), data = "ignored")
        }

        val intent = whenever { shadowOf(activity).nextStartedActivity }

        then {
            assertEquals(Intent.ACTION_VIEW, intent.action)
            assertEquals("https://example.test/page?x=1", intent.dataString)
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun whenOpeningThrowsOnFailureFiresWithTheErrorAndItIsLogged() = eventTest { harness ->
        given { ActivityHolder.release() }

        whenever { harness.run(open("https://example.test")) }

        then {
            assertEquals("ActivityHolder: Activity not provided", assertIs<RuntimeException>(harness.dataOf("onFailure")).message)
            assertEquals(listOf("onFailure"), harness.ran)
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("OpenExternalLinkEventRunner"), it) }
        }
    }
}
