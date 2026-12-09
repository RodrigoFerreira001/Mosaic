package dev.catbit.mosaic.sample.client

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import kotlinx.coroutines.flow.MutableSharedFlow

class MainActivity : ComponentActivity() {

    private val links = MutableSharedFlow<String>(extraBufferCapacity = 1)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val navigationConfig = MosaicNavigationConfig(
            initialDeepLink = intent.dataString.takeIf { savedInstanceState == null },
            deepLinks = links
        )
        setContent {
            App(navigationConfig)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.dataString?.let { links.tryEmit(it) }
    }
}
