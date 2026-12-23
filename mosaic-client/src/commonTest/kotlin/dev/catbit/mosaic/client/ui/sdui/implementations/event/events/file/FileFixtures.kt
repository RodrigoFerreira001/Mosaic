package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.file

import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.test.support.EventHarness
import kotlin.random.Random

/** The client's real file storage, the one the event under test works on. */
val EventHarness.files get() = screen.koin.get<MosaicFileSystem>()

/** A directory name no other test uses: folders outlive a test, only the files at the root are cleared. */
fun freshDirectory() = "t${Random.nextLong().toULong()}"

suspend fun EventHarness.save(vararg files: Pair<String, String>) =
    files.forEach { (name, content) -> this.files.saveFile(name, content.encodeToByteArray()) }

suspend fun EventHarness.textOf(fileName: String) = files.getFile(fileName)?.decodeToString()
