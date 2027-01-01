package dev.catbit.mosaic.client.device

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.catbit.mosaic.client.application.MosaicApplication

/** The app under test: a [MosaicApplication] that talks to the server of the test. */
class DeviceAppActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val server = requireNotNull(intent.getStringExtra(SERVER))
        val id = requireNotNull(intent.getStringExtra(ID))
        setContent { MosaicApplication(applicationId = id, baseUrl = server) { } }
    }

    companion object {
        const val SERVER = "server"
        const val ID = "id"
    }
}
