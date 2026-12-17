package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.Flow

/**
 * File storage of the client. Every path is relative to the files root, which is `/`: `""`, `/`, `.`
 * and any path made only of `..` all name the root itself. A path is normalised once before it
 * reaches the platform — `\` counts as `/`, empty and `.` segments are dropped, and each `..` removes
 * the previous segment but never climbs above the root — so no spelling can leave the files root, and
 * the platform storage only ever sees the normalised text.
 *
 * The root is a directory of its own, next to the one that holds the local database, so the database
 * is not reachable from here under any name. Every operation first waits for [awaitStorageReady], which
 * the app uses to hold file events back until the one-time storage migration has finished. Deleting the root deletes the files listed there and
 * leaves the root in place.
 */
class MosaicFileSystemImpl(
    private val awaitStorageReady: suspend () -> Unit = {}
) : MosaicFileSystem {

    private fun normalise(path: String): String {
        val resolved = ArrayDeque<String>()
        path.replace('\\', '/').split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> resolved.removeLastOrNull()
                else -> resolved.addLast(segment)
            }
        }
        return resolved.joinToString("/")
    }

    override suspend fun saveFile(
        fileName: String,
        data: ByteArray
    ) {
        awaitStorageReady()
        PlatformFileHandler.saveFile(normalise(fileName), data)
    }

    override suspend fun getFile(
        fileName: String
    ): ByteArray? {
        awaitStorageReady()
        return PlatformFileHandler.getFile(normalise(fileName))
    }

    override suspend fun getFilePlatformFile(
        fileName: String
    ): PlatformFile? {
        awaitStorageReady()
        return PlatformFileHandler.getFilePlatformFile(normalise(fileName))
    }

    override suspend fun listFiles(
        directory: String
    ): List<String>? {
        awaitStorageReady()
        return PlatformFileHandler.listFiles(normalise(directory))
    }

    override suspend fun deleteFile(
        fileName: String
    ) {
        awaitStorageReady()
        val path = normalise(fileName)
        if (path.isEmpty()) {
            PlatformFileHandler.listFiles(path).orEmpty().forEach { PlatformFileHandler.deleteFile(it) }
            return
        }
        PlatformFileHandler.deleteFile(path)
    }

    override suspend fun fileExists(fileName: String): Boolean {
        awaitStorageReady()
        val path = normalise(fileName)
        if (path.isEmpty()) return true
        return PlatformFileHandler.fileExists(path)
    }

    override suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) {
        awaitStorageReady()
        PlatformFileHandler.saveFileStreaming(normalise(fileName), data)
    }

    override suspend fun getFileStreaming(fileName: String): Flow<ByteArray>? {
        awaitStorageReady()
        return PlatformFileHandler.getFileStreaming(normalise(fileName))
    }
}
