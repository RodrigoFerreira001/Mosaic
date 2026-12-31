package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import dev.catbit.mosaic.client.application.ActivityHolder
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.exceptions.DownloadCancelledException
import dev.catbit.mosaic.client.exceptions.MissingRequestUrlException
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.FakeMosaicRepository
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.koin.dsl.module
import org.robolectric.Robolectric
import org.robolectric.shadows.ShadowDownloadManager
import org.robolectric.Shadows.shadowOf
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.BeforeTest
import kotlin.test.Test

class DownloadFileEventTest : PlatformUiTest() {

    private lateinit var system: ShadowDownloadManager

    @BeforeTest
    fun provideTheActivity() {
        val activity = Robolectric.buildActivity(Activity::class.java).setup().get()
        ActivityHolder.provideActivity(activity)
        system = shadowOf(activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager)
    }

    @AfterTest
    fun releaseTheActivity() = ActivityHolder.release()

    private fun download(url: String? = "https://files.test/a.pdf", body: Any? = null, headers: Map<String, String>? = null, mimeType: String? = null) =
        DownloadFileEventSchema(
            "download", EventTriggers.onClick(), downloadListeners(), url, HttpMethod.GET, body, headers, "a.pdf", mimeType, TimeoutsSchema(requestTimeoutMillis = 1)
        )

    /** The request the event handed to the system, once it has. */
    private suspend fun enqueued() = withContext(Dispatchers.Default) {
        while (system.requestCount == 0) delay(5)
        shadowOf(system.getRequest(0))
    }

    private suspend fun <T> CoroutineScope.run(harness: EventHarness, event: DownloadFileEventSchema, system: suspend () -> T): T {
        val end = async { harness.runToEnd(event, data = "ignored") }
        return system().also { end.await() }
    }

    @Test
    fun theSystemDownloadsTheUrlIntoThePublicFolderAndBothOutcomesCarryTheTargetName() = eventTest { harness ->
        val request = whenever {
            run(harness, download(headers = mapOf("X-Call" to "1"))) {
                enqueued().apply {
                    setTotalSize(100)
                    setBytesSoFar(100)
                    setStatus(DownloadManager.STATUS_SUCCESSFUL)
                }
            }
        }

        then {
            assertEquals("https://files.test/a.pdf", request.uri.toString())
            assertTrue(request.destination.toString().endsWith("/Download/a.pdf"), "${request.destination}")
            assertEquals(listOf("X-Call" to "1"), request.requestHeaders.map { it.first to it.second })
            assertEquals(listOf("onStart", "onDownloadFinish", "onSuccess"), harness.ranWithoutProgress())
            assertEquals(listOf<Any?>(null, "a.pdf", "a.pdf"), listOf("onStart", "onDownloadFinish", "onSuccess").map(harness::dataOf))
            assertEquals(1f, harness.received.last { it.first == "onDownloadProgress" }.second)
        }
    }

    @Test
    fun theMimeTypeIsTheOneGiven() = eventTest { harness ->
        val request = whenever {
            run(harness, download(mimeType = "text/x-own")) { enqueued().apply { setStatus(DownloadManager.STATUS_SUCCESSFUL) } }
        }

        then { assertEquals("text/x-own", request.mimeType.toString()) }
    }

    @Test
    fun aDownloadTheSystemFailsFiresOnDownloadFailureThenOnFailureAndIsLogged() = eventTest { harness ->
        whenever { run(harness, download()) { enqueued().setStatus(DownloadManager.STATUS_FAILED) } }

        then {
            assertEquals(listOf("onStart", "onDownloadFailure", "onFailure"), harness.ranWithoutProgress())
            listOf("onDownloadFailure", "onFailure").forEach { assertIs<IllegalStateException>(harness.dataOf(it)) }
            harness.screen.logger.errors.single().let { assertTrue(it.startsWith("DownloadFileEventRunner"), it) }
        }
    }

    @Test
    fun withoutAnyUrlItFailsWithoutADownload() = eventTest(storage = true) { harness ->
        whenever { harness.runToEnd(download(url = null)) }

        then {
            assertEquals(listOf("onStart", "onDownloadFailure", "onFailure"), harness.ran)
            assertIs<MissingRequestUrlException>(harness.dataOf("onFailure"))
            assertEquals(0, system.requestCount)
        }
    }

    // Only the iOS save dialog cancels a download, so the cancellation comes from the repository here.
    @Test
    fun aDownloadTheUserCancelsFiresOnlyOnCancelledWithoutData() = eventTest(
        additionalModule = module {
            single<MosaicRepository> {
                object : MosaicRepository by FakeMosaicRepository(GraphModel(persistentListOf(), "home")) {
                    override suspend fun downloadFile(
                        url: String?, headers: Map<String, String>?, timeouts: TimeoutsSchema?, body: Any?, httpMethod: io.ktor.http.HttpMethod,
                        targetFileName: String, mimeType: String?, onProgress: suspend (Float) -> Unit,
                        onDownloadFinished: suspend () -> Unit, onDownloadFailure: suspend (Throwable) -> Unit
                    ) = Result.success(onDownloadFailure(DownloadCancelledException()))
                }
            }
        }
    ) { harness ->
        whenever { harness.runToEnd(download()) }

        then {
            assertEquals<List<Pair<String, Any?>>>(listOf("onStart" to null, "onCancelled" to null), harness.received)
            assertEquals(emptyList(), harness.screen.logger.errors)
        }
    }

    @Test
    fun cancellingTheEventDuringTheDownloadFiresNothingElse() = eventTest { harness ->
        whenever { harness.cancelDuring(download()) { enqueued() } }

        then { assertEquals(listOf("onStart"), harness.ranWithoutProgress()) }
    }
}
