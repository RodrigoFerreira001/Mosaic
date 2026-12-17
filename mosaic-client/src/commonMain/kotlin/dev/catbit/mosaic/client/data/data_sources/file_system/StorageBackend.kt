package dev.catbit.mosaic.client.data.data_sources.file_system

internal data class StorageEntry(val name: String, val isDirectory: Boolean)

/**
 * The few storage primitives the one-time storage migration needs, over absolute paths on the
 * platforms that have a real file system and over names in the origin's private file system on the
 * web. [rename] returns `false` where the platform cannot move an entry in place (the web), and the
 * migration then copies and deletes instead.
 */
internal interface StorageBackend {
    suspend fun list(path: String): List<StorageEntry>?
    suspend fun exists(path: String): Boolean
    suspend fun size(path: String): Long?
    suspend fun rename(from: String, to: String): Boolean
    suspend fun copyFile(from: String, to: String)
    suspend fun delete(path: String)
    suspend fun createDirectories(path: String)
    suspend fun writeEmptyFile(path: String)
    fun join(parent: String, child: String): String
}

internal expect fun createStorageBackend(): StorageBackend
