package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file.open_file_picker

import dev.catbit.mosaic.client.extensions.asChunkedFlow
import dev.catbit.mosaic.client.extensions.toFileKitMode
import dev.catbit.mosaic.client.extensions.toFileKitType
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file.decodeAsJsonMap
import dev.catbit.mosaic.core.data.schemas.event.events.file.FileOutputType
import dev.catbit.mosaic.core.data.schemas.event.events.file.OpenFilePickerEventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.core.extensions.runSafely
import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.dialogs.openFilePicker
import io.github.vinceglb.filekit.readBytes
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

object OpenFilePickerEventRunner : EventRunner<OpenFilePickerEventSchema> {
    @OptIn(ExperimentalEncodingApi::class)
    override suspend fun EventRunningScope.runEvent(event: OpenFilePickerEventSchema) {
        with(event) {
            runSafely(onError = { onTrigger(EventTriggers.onFailure(), it) }) {
                val pickedFile = FileKit.openFilePicker(
                    type = fileType.toFileKitType(),
                    mode = pickMode.toFileKitMode()
                )

                if (pickedFile == null) {
                    onTrigger(EventTriggers.onCancelled())
                    return
                }

                when (outputType) {
                    FileOutputType.PlatformFile -> onTrigger(EventTriggers.onSuccess(), pickedFile)
                    FileOutputType.ArrayOfBytes -> onTrigger(EventTriggers.onSuccess(), pickedFile.readBytes())
                    FileOutputType.FlowOfBytes -> onTrigger(EventTriggers.onSuccess(), pickedFile.asChunkedFlow())
                    FileOutputType.MapObject -> onTrigger(EventTriggers.onSuccess(), pickedFile.readBytes().decodeAsJsonMap())
                    FileOutputType.Base64 ->
                        onTrigger(EventTriggers.onSuccess(), Base64.Default.encode(pickedFile.readBytes()))
                }
            }
        }
    }
}
