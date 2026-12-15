package dev.catbit.mosaic.client.data.data_sources.file_system

import dev.catbit.mosaic.client.exceptions.ProtectedFileException
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.Flow

/**
 * File storage of the client. When [applicationId] is given, the local database files
 * (`<applicationId>_database` and anything that starts with that name, such as SQLite's journal
 * files) are protected: they never show up in a listing, and any other operation on them throws a
 * [ProtectedFileException]. Paths are normalised first, so `./x`, `a/../x` and `\` separators do not
 * get around the protection. Deleting the storage root (`""` or `/`) deletes the files listed there,
 * which never include the protected ones.
 */
class MosaicFileSystemImpl(
    applicationId: String? = null
) : MosaicFileSystem {

    private val protectedPrefix = applicationId?.let { "${it}_database" }

    private fun segmentsOf(path: String): List<String> {
        val resolved = ArrayDeque<String>()
        path.replace('\\', '/').split('/').forEach { segment ->
            when (segment) {
                "", "." -> Unit
                ".." -> resolved.removeLastOrNull()
                else -> resolved.addLast(segment)
            }
        }
        return resolved.toList()
    }

    private fun isProtected(path: String): Boolean {
        val prefix = protectedPrefix ?: return false
        return segmentsOf(path).firstOrNull()?.startsWith(prefix, ignoreCase = true) == true
    }

    private fun guard(path: String) {
        if (isProtected(path)) throw ProtectedFileException(path)
    }

    override suspend fun saveFile(
        fileName: String,
        data: ByteArray
    ) {
        guard(fileName)
        PlatformFileHandler.saveFile(fileName, data)
    }

    override suspend fun getFile(
        fileName: String
    ): ByteArray? {
        guard(fileName)
        return PlatformFileHandler.getFile(fileName)
    }

    override suspend fun getFilePlatformFile(
        fileName: String
    ): PlatformFile? {
        guard(fileName)
        return PlatformFileHandler.getFilePlatformFile(fileName)
    }

    override suspend fun listFiles(
        directory: String
    ): List<String>? {
        guard(directory)
        return PlatformFileHandler.listFiles(directory)?.filterNot(::isProtected)
    }

    override suspend fun deleteFile(
        fileName: String
    ) {
        guard(fileName)
        if (segmentsOf(fileName).isEmpty()) {
            listFiles(fileName).orEmpty().forEach { PlatformFileHandler.deleteFile(it) }
            return
        }
        PlatformFileHandler.deleteFile(fileName)
    }

    override suspend fun fileExists(fileName: String): Boolean {
        guard(fileName)
        if (segmentsOf(fileName).isEmpty()) return true
        return PlatformFileHandler.fileExists(fileName)
    }

    override suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>) {
        guard(fileName)
        PlatformFileHandler.saveFileStreaming(fileName, data)
    }

    override suspend fun getFileStreaming(fileName: String): Flow<ByteArray>? {
        guard(fileName)
        return PlatformFileHandler.getFileStreaming(fileName)
    }
}
