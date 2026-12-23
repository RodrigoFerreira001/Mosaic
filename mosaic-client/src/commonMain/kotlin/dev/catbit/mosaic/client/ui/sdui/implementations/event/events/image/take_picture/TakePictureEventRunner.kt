package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.image.take_picture

import dev.catbit.mosaic.client.extensions.compressImage
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.image.ImageResizeOptions
import dev.catbit.mosaic.core.data.schemas.event.events.image.TakePictureEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.domain.base.IO
import dev.catbit.mosaic.core.extensions.runSafely
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object TakePictureEventRunner : EventRunner<TakePictureEventSchema> {
    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun EventRunningScope.runEvent(event: TakePictureEventSchema) {
        with(event) {
            withContext(Dispatchers.IO) {
                runSafely(onError = { onTrigger(EventTriggers.onFailure(), it) }) {
                    val rawBytes = get<CameraManager>().takePicture()

                    if (rawBytes == null) {
                        onTrigger(EventTriggers.onCancelled())
                        return@withContext
                    }

                    val finalBytes = compression?.let { compressImage(rawBytes, it, resize ?: ImageResizeOptions()) } ?: rawBytes

                    val outputData = when (outputType) {
                        TakePictureEventSchema.OutputType.ArrayOfBytes -> finalBytes
                        TakePictureEventSchema.OutputType.Base64 -> Base64.encode(finalBytes)
                    }

                    onTrigger(EventTriggers.onSuccess(), outputData)
                }
            }
        }
    }
}
