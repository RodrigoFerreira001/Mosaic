package dev.catbit.mosaic.client.data.data_sources.network

import android.app.DownloadManager
import android.content.Context
import dev.catbit.mosaic.client.application.ActivityHolder
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.failureOf
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondOk
import io.ktor.client.HttpClient
import io.ktor.http.HttpMethod
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.TestScope
import org.robolectric.Shadows.shadowOf
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.BeforeTest
import kotlin.test.Test

/** The public download is the system's [DownloadManager]; `DownloadFileEventTest` covers it as the event sees it. */
class DownloadPlatformFileAndroidTest : KtorDownloadContract() {

    private lateinit var manager: DownloadManager

    private val system get() = shadowOf(manager)

    private val progress = mutableListOf<Float>()

    @BeforeTest
    fun provideTheActivity() {
        val activity = hostActivity()
        ActivityHolder.provideActivity(activity)
        manager = activity.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    }

    @AfterTest
    fun releaseTheActivity() = ActivityHolder.release()

    private val enqueued get() = shadowOf(system.getRequest(system.requestCount - 1L))

    private suspend fun download(
        name: String = "a.pdf", method: HttpMethod = HttpMethod.Get, body: String? = null, query: Map<String, Any?>? = null
    ) = downloadPlatformFileToPublicStorage(
        HttpClient(MockEngine { respondOk() }), "https://files.test/a?v=1", emptyMap(), body, method, query, null, name, null, { progress += it }, { }
    )

    private fun TestScope.downloading(block: suspend () -> Unit) = async(start = CoroutineStart.UNDISPATCHED) { failureOf { block() } }

    @Test
    fun theQueryParametersWithAValueJoinTheOnesOfTheUrl() = coroutineTestCase {
        whenever {
            val download = downloading { download(query = mapOf("page" to 2, "q" to "a b", "none" to null)) }
            enqueued.setStatus(DownloadManager.STATUS_SUCCESSFUL)
            download.await()
        }

        then { assertEquals("https://files.test/a?v=1&page=2&q=a%20b", enqueued.uri.toString()) }
    }

    @Test
    fun onlyAGetWithoutABodyIsHandedToTheSystem() = coroutineTestCase {
        forEachCase(mapOf("a POST" to (HttpMethod.Post to null), "a GET with a body" to (HttpMethod.Get to "{}"))) { (_, request) ->
            val failure = whenever { failureOf { download(method = request.first, body = request.second) } }

            then {
                assertIs<UnsupportedOperationException>(failure)
                assertEquals(0, system.requestCount)
            }
        }
    }

    @Test
    fun progressFollowsTheSystemUntilItEnds() = coroutineTestCase {
        whenever {
            val download = downloading { download() }
            listOf(25L, 75L, 100L).forEach { bytes ->
                enqueued.setTotalSize(100)
                enqueued.setBytesSoFar(bytes)
                if (bytes == 100L) enqueued.setStatus(DownloadManager.STATUS_SUCCESSFUL)
                advanceTimeBy(500)
                runCurrent()
            }
            download.await()
        }

        then { assertEquals(listOf(0.25f, 0.75f, 1f), progress) }
    }

    @Test
    fun aDownloadTheUserRemovesFromTheSystemFails() = coroutineTestCase {
        val failure = whenever {
            val download = downloading { download() }
            manager.remove(0L)
            download.await()
        }

        then { assertEquals("DownloadManager lost track of download id 0", failure?.message) }
    }

    @Test
    fun aFailedDownloadTellsTheSystemsReason() = coroutineTestCase {
        val failure = whenever {
            val download = downloading { download("report.pdf") }
            enqueued.setStatus(DownloadManager.STATUS_FAILED)
            download.await()
        }

        then { assertEquals("DownloadManager failed for 'report.pdf' (reason=0)", failure?.message) }
    }
}
