package dev.catbit.mosaic.client.camera

import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.useContents
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.AVFoundation.AVAuthorizationStatusDenied
import platform.AVFoundation.AVAuthorizationStatusRestricted
import platform.AVFoundation.AVCaptureDevice
import platform.AVFoundation.AVMediaTypeVideo
import platform.AVFoundation.authorizationStatusForMediaType
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSData
import platform.UIKit.UIApplication
import platform.UIKit.UIGraphicsImageRenderer
import platform.UIKit.UIImage
import platform.UIKit.UIImageOrientation
import platform.UIKit.UIImagePNGRepresentation
import platform.UIKit.UIImagePickerController
import platform.UIKit.UIImagePickerControllerDelegateProtocol
import platform.UIKit.UIImagePickerControllerOriginalImage
import platform.UIKit.UIImagePickerControllerSourceType
import platform.UIKit.UINavigationControllerDelegateProtocol
import platform.UIKit.UISceneActivationStateForegroundActive
import platform.UIKit.UIViewController
import platform.UIKit.UIWindowScene
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.darwin.NSObject
import platform.posix.memcpy

class IOSCameraManager : CameraManager {

    // Keeps a strong reference alive for the duration of the pick — UIImagePickerController.delegate is weak.
    private var pickerDelegate: NSObject? = null

    override suspend fun takePicture(): ByteArray? = withContext(Dispatchers.Main) {
        if (!UIImagePickerController.isSourceTypeAvailable(
                UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
            )
        ) {
            throw IllegalStateException("The device has no camera available")
        }
        val access = AVCaptureDevice.authorizationStatusForMediaType(AVMediaTypeVideo)
        if (access == AVAuthorizationStatusDenied || access == AVAuthorizationStatusRestricted) {
            throw IllegalStateException("The app has no permission to use the camera")
        }

        val presenter = topMostViewController() ?: throw IllegalStateException("There is no window to show the camera in")

        val image = suspendCancellableCoroutine<UIImage?> { continuation ->
            val delegate = CameraPickerDelegate { picked ->
                pickerDelegate = null
                continuation.resumeWith(picked)
            }
            pickerDelegate = delegate

            val pickerController = UIImagePickerController().apply {
                sourceType = UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera
                this.delegate = delegate
            }

            continuation.invokeOnCancellation {
                dispatch_async(dispatch_get_main_queue()) {
                    pickerDelegate = null
                    pickerController.dismissViewControllerAnimated(true, null)
                }
            }

            presenter.presentViewController(pickerController, animated = true, completion = null)
        }

        image?.let { toPngBytes(it.rotateToUprightOrientation()) }
    }

    // UIImagePNGRepresentation has no orientation metadata (unlike JPEG's EXIF tag) to fall back
    // on, so the camera's raw sensor rotation must be baked into the pixels before encoding.
    @OptIn(ExperimentalForeignApi::class)
    private fun UIImage.rotateToUprightOrientation(): UIImage {
        if (imageOrientation == UIImageOrientation.UIImageOrientationUp) return this

        val renderer = UIGraphicsImageRenderer(size = size)
        return renderer.imageWithActions { _ ->
            drawInRect(size.useContents { CGRectMake(0.0, 0.0, width, height) })
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun toPngBytes(image: UIImage): ByteArray {
        val data: NSData = UIImagePNGRepresentation(image) ?: throw IllegalStateException("The photo cannot be encoded")
        return ByteArray(data.length.toInt()).apply {
            usePinned { pinned ->
                memcpy(pinned.addressOf(0), data.bytes, data.length)
            }
        }
    }

    private fun topMostViewController(): UIViewController? {
        val keyWindow = UIApplication.sharedApplication.connectedScenes
            .filterIsInstance<UIWindowScene>()
            .firstOrNull { it.activationState == UISceneActivationStateForegroundActive }
            ?.keyWindow

        var top = keyWindow?.rootViewController
        while (top?.presentedViewController != null) {
            top = top.presentedViewController
        }
        return top
    }
}

private class CameraPickerDelegate(
    private val onImagePicked: (Result<UIImage?>) -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(
        picker: UIImagePickerController,
        didFinishPickingMediaWithInfo: Map<Any?, *>
    ) {
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        picker.dismissViewControllerAnimated(true, null)
        onImagePicked(if (image != null) Result.success(image) else Result.failure(IllegalStateException("The camera returned no photo")))
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        picker.dismissViewControllerAnimated(true, null)
        onImagePicked(Result.success(null))
    }
}
