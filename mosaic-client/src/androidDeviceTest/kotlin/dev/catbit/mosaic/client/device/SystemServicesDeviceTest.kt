package dev.catbit.mosaic.client.device

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import dev.catbit.mosaic.core.data.schemas.event.events.networking.DownloadFileEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.system.OpenExternalLinkEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.data.schemas.network.HttpMethod
import dev.catbit.mosaic.test.assertSameBytes
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import kotlin.test.assertEquals
import kotlin.test.Test

private const val BROWSER = "com.android.chrome"

@RunWith(AndroidJUnit4::class)
class SystemServicesDeviceTest {

    private val name = "mosaic-${System.nanoTime()}.bin"

    private val content = ByteArray(50_000) { (it % 251).toByte() }

    private fun download(url: String) = DownloadFileEventSchema(
        id = "download",
        trigger = EventTriggers.onClick(),
        events = persistentListOf(ends("downloaded", EventTriggers.onSuccess()), ends("failed", EventTriggers.onFailure())),
        url = url,
        method = HttpMethod.GET,
        body = null,
        headers = null,
        targetFileName = name,
        mimeType = null
    )

    @Test
    fun theSystemDownloadsAFileIntoThePublicFolder() = deviceTest(files = mapOf("/report.bin" to content), event = { download("$it/report.bin") }) {
        val downloaded = whenever {
            tapButton()
            assertEnds("downloaded")
            shell("cat /sdcard/Download/$name").also { shell("rm /sdcard/Download/$name") }
        }

        then { assertSameBytes(content, downloaded) }
    }

    @Test
    fun aDownloadTheServerDoesNotHaveFails() = deviceTest(event = { download("$it/missing.bin") }) {
        whenever { tapButton() }

        then { assertEnds("failed") }
    }

    @Test
    fun aLinkOpensInTheBrowserOfTheDevice() = deviceTest(
        event = { OpenExternalLinkEventSchema("open", EventTriggers.onClick(), persistentListOf(), "$it/page") }
    ) {
        whenever {
            tapButton()
            find(By.pkg(BROWSER))
        }

        then { assertEquals(BROWSER, device.currentPackageName) }
    }
}
