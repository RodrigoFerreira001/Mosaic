@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.camera

import dev.catbit.mosaic.client.generated.resources.Res
import dev.catbit.mosaic.client.generated.resources.mosaic_camera_cancel
import dev.catbit.mosaic.client.generated.resources.mosaic_camera_capture
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import kotlin.js.Promise
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.await
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.khronos.webgl.Int8Array
import org.khronos.webgl.toByteArray

class WasmJsCameraManager : CameraManager {
    override suspend fun takePicture(): ByteArray? {
        val session = jsOpenCamera(
            captureLabel = label(Res.string.mosaic_camera_capture, default = "Capture"),
            cancelLabel = label(Res.string.mosaic_camera_cancel, default = "Cancel")
        )
        return try {
            jsPicture(session).await()?.toByteArray()
        } finally {
            jsCloseCamera(session)
        }
    }

    // The browser downloads the texts when they are first used, and a photo does not need a connection.
    private suspend fun label(resource: StringResource, default: String) = try {
        getString(resource)
    } catch (e: CancellationException) {
        throw e
    } catch (_: Throwable) {
        default
    }
}

@JsFun(
    """(captureLabel, cancelLabel) => {
    const session = {};
    session.picture = new Promise((resolve, reject) => {
    const overlay = document.createElement('div');
    overlay.style.cssText = 'position:fixed;inset:0;z-index:2147483647;background:#000;' +
        'display:flex;flex-direction:column;align-items:center;justify-content:center;';

    const video = document.createElement('video');
    video.autoplay = true;
    // Browsers only start a video by themselves when it is muted.
    video.muted = true;
    video.playsInline = true;
    video.style.cssText = 'max-width:100%;max-height:80%;';

    const controls = document.createElement('div');
    controls.style.cssText = 'margin-top:16px;display:flex;gap:12px;';

    const captureBtn = document.createElement('button');
    captureBtn.textContent = captureLabel;
    const cancelBtn = document.createElement('button');
    cancelBtn.textContent = cancelLabel;

    controls.appendChild(captureBtn);
    controls.appendChild(cancelBtn);
    overlay.appendChild(video);
    overlay.appendChild(controls);
    document.body.appendChild(overlay);

    let stream = null;
    let settled = false;

    function finish(value) {
        if (settled) return;
        settled = true;
        if (stream) stream.getTracks().forEach((t) => t.stop());
        overlay.remove();
        resolve(value);
    }

    function fail(message) {
        if (settled) return;
        settled = true;
        if (stream) stream.getTracks().forEach((t) => t.stop());
        overlay.remove();
        reject(new Error(message));
    }

    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
        fail('Camera is not available in this browser');
    } else {
        navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } })
            .then((s) => {
                if (settled) { s.getTracks().forEach((t) => t.stop()); return; }
                stream = s;
                video.srcObject = s;
            })
            .catch((e) => fail((e && e.name ? e.name + ': ' : '') + (e && e.message ? e.message : 'Camera could not be opened')));
    }

    session.close = () => finish(null);
    cancelBtn.onclick = session.close;

    captureBtn.onclick = () => {
        const canvas = document.createElement('canvas');
        canvas.width = video.videoWidth || 1280;
        canvas.height = video.videoHeight || 720;
        canvas.getContext('2d').drawImage(video, 0, 0, canvas.width, canvas.height);
        canvas.toBlob((blob) => {
            if (!blob) { fail('The captured frame could not be encoded'); return; }
            blob.arrayBuffer().then((buf) => finish(new Int8Array(buf)));
        }, 'image/png');
    };
    });
    return session;
}"""
)
private external fun jsOpenCamera(captureLabel: String, cancelLabel: String): JsAny

@JsFun("(session) => session.picture")
private external fun jsPicture(session: JsAny): Promise<Int8Array?>

@JsFun("(session) => session.close()")
private external fun jsCloseCamera(session: JsAny)

