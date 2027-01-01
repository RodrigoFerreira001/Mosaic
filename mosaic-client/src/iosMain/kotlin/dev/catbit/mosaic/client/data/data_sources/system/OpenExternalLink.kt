package dev.catbit.mosaic.client.data.data_sources.system

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.Foundation.NSURL
import platform.UIKit.UIApplication
import kotlin.coroutines.resume

internal actual suspend fun openExternalLink(url: String) {
    val nsUrl = requireNotNull(NSURL.URLWithString(url)) { "'$url' is not an address" }
    val opened = withContext(Dispatchers.Main) {
        suspendCancellableCoroutine { continuation ->
            UIApplication.sharedApplication.openURL(nsUrl, options = emptyMap<Any?, Any?>()) { continuation.resume(it) }
        }
    }
    check(opened) { "Nothing on the device opens '$url'" }
}
