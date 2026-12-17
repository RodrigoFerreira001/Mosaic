package dev.catbit.mosaic.client.data.data_sources.file_system

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem

private class NativeStorageBackend : StorageBackend {

    override suspend fun list(path: String): List<StorageEntry>? {
        val directory = Path(path)
        if (SystemFileSystem.metadataOrNull(directory)?.isDirectory != true) return null
        return SystemFileSystem.list(directory).map {
            StorageEntry(name = it.name, isDirectory = SystemFileSystem.metadataOrNull(it)?.isDirectory == true)
        }
    }

    override suspend fun exists(path: String) = SystemFileSystem.exists(Path(path))

    override suspend fun size(path: String): Long? = SystemFileSystem.metadataOrNull(Path(path))?.size

    override suspend fun rename(from: String, to: String): Boolean {
        SystemFileSystem.atomicMove(Path(from), Path(to))
        return true
    }

    override suspend fun copyFile(from: String, to: String) {
        SystemFileSystem.source(Path(from)).buffered().use { source ->
            SystemFileSystem.sink(Path(to)).buffered().use { sink ->
                val buffer = ByteArray(COPY_CHUNK_SIZE)
                while (!source.exhausted()) {
                    val read = source.readAtMostTo(buffer)
                    if (read > 0) sink.write(buffer, 0, read)
                }
            }
        }
    }

    override suspend fun delete(path: String) {
        val target = Path(path)
        val metadata = SystemFileSystem.metadataOrNull(target) ?: return
        if (metadata.isDirectory) {
            SystemFileSystem.list(target).forEach { delete(it.toString()) }
        }
        SystemFileSystem.delete(target, mustExist = false)
    }

    override suspend fun createDirectories(path: String) {
        SystemFileSystem.createDirectories(Path(path), mustCreate = false)
    }

    override suspend fun writeEmptyFile(path: String) {
        SystemFileSystem.sink(Path(path)).buffered().close()
    }

    override fun join(parent: String, child: String) = if (parent.isEmpty()) child else Path(parent, child).toString()

    private companion object {
        const val COPY_CHUNK_SIZE = 64 * 1024
    }
}

internal actual fun createStorageBackend(): StorageBackend = NativeStorageBackend()
