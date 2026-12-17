package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.createDirectories
import io.github.vinceglb.filekit.delete
import io.github.vinceglb.filekit.exists
import io.github.vinceglb.filekit.parent
import io.github.vinceglb.filekit.readBytes
import io.github.vinceglb.filekit.sink
import io.github.vinceglb.filekit.source
import io.github.vinceglb.filekit.write
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

actual object PlatformFileHandler {

    private const val STREAM_CHUNK_SIZE = 64 * 1024

    private val root: PlatformFile get() = PlatformFile(StorageLayout.filesRootPath)

    private suspend fun ensureParentExists(file: PlatformFile) {
        file.parent()?.takeIf { !it.exists() }?.createDirectories()
    }

    actual suspend fun saveFile(
        fileName: String,
        data: ByteArray
    ) {
        val file = PlatformFile(root, fileName)
        ensureParentExists(file)
        file.write(data)
    }

    actual suspend fun getFile(
        fileName: String
    ): ByteArray? {
        val file = PlatformFile(root, fileName)
        return if (file.exists()) file.readBytes() else null
    }

    actual suspend fun getFilePlatformFile(fileName: String): PlatformFile? {
        val file = PlatformFile(root, fileName)
        return file.takeIf { it.exists() }
    }

    actual suspend fun listFiles(directory: String): List<String>? {
        val rootPath = Path(StorageLayout.filesRootPath)
        SystemFileSystem.createDirectories(rootPath)
        val target = Path(rootPath, directory)
        if (SystemFileSystem.metadataOrNull(target)?.isDirectory != true) return null
        return SystemFileSystem.list(target)
            .filter { SystemFileSystem.metadataOrNull(it)?.isRegularFile == true }
            .map { it.toString().removePrefix(rootPath.toString()).replace('\\', '/').trimStart('/') }
    }

    actual suspend fun deleteFile(fileName: String) {
        PlatformFile(root, fileName).delete(mustExist = false)
    }

    actual suspend fun fileExists(fileName: String): Boolean =
        PlatformFile(root, fileName).exists()

    actual suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) {
        val file = PlatformFile(root, fileName)
        ensureParentExists(file)
        file.sink().buffered().use { sink ->
            data.collect { chunk -> sink.write(chunk) }
        }
    }

    actual suspend fun getFileStreaming(fileName: String): Flow<ByteArray>? {
        val file = PlatformFile(root, fileName)
        if (!file.exists()) return null
        return flow {
            file.source().buffered().use { src ->
                val buffer = ByteArray(STREAM_CHUNK_SIZE)
                while (!src.exhausted()) {
                    val read = src.readAtMostTo(buffer)
                    if (read > 0) emit(buffer.copyOfRange(0, read))
                }
            }
        }
    }
}