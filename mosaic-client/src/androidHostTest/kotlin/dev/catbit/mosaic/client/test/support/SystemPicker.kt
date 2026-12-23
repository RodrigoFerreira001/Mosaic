package dev.catbit.mosaic.client.test.support

import android.content.Intent
import android.net.Uri
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.contract.ActivityResultContract
import androidx.core.app.ActivityOptionsCompat
import io.github.vinceglb.filekit.dialogs.init
import io.github.vinceglb.filekit.FileKit
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.MutableStateFlow
import org.robolectric.RuntimeEnvironment
import java.io.File

/**
 * The system picker on the other side of FileKit: it records the intent of every launch and answers it
 * with [answer], the way the user choosing a file (its [Uri]) or backing out (`null`) would. A picker
 * that does not [answers] stays open.
 */
class SystemPicker(private val answers: Boolean = true, private val answer: () -> Uri? = { null }) : ActivityResultRegistry() {
    private val launched = MutableStateFlow(emptyList<Intent>())
    val launches get() = launched.value

    init {
        FileKit.init(this)
    }

    suspend fun awaitLaunch() = launched.first { it.isNotEmpty() }

    override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
        launched.value += contract.createIntent(RuntimeEnvironment.getApplication(), input)
        if (answers) {
            val uri = answer()
            dispatchResult(requestCode, if (uri == null) android.app.Activity.RESULT_CANCELED else android.app.Activity.RESULT_OK, uri?.let { Intent().setData(it) })
        }
    }
}

/** A file on the device outside the app's storage, as the picker would return it. */
fun deviceFile(name: String, content: ByteArray): Uri =
    Uri.fromFile(File(RuntimeEnvironment.getApplication().cacheDir, name).apply { writeBytes(content) })
