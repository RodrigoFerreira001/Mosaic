package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.flow.Flow

/**
 * The client's file storage, as the file events see it: a tree of files whose root is `/`.
 *
 * Paths are relative to that root and are normalised before use (see [MosaicFileSystemImpl]), so none
 * can name anything outside it. The local database is kept in a separate directory and is not part of
 * this tree. [listFiles] returns paths relative to the root, and the root itself is named by `""`.
 */
interface MosaicFileSystem {
    suspend fun saveFile(
        fileName: String,
        data: ByteArray
    )
    suspend fun getFile(fileName: String): ByteArray?
    suspend fun getFilePlatformFile(fileName: String): PlatformFile?
    suspend fun listFiles(directory: String): List<String>?
    suspend fun deleteFile(fileName: String)
    suspend fun fileExists(fileName: String): Boolean
    suspend fun saveFileStreaming(fileName: String, data: Flow<ByteArray>)
    suspend fun getFileStreaming(fileName: String): Flow<ByteArray>?
}