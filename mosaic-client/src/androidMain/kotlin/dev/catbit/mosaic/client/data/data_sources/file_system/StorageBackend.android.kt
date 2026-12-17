package dev.catbit.mosaic.client.data.data_sources.file_system

internal actual fun createStorageBackend(): StorageBackend = object : StorageBackend {
    private fun unsupported(): Nothing = error("Android keeps files and database in separate directories and never migrates")
    override suspend fun list(path: String) = unsupported()
    override suspend fun exists(path: String) = unsupported()
    override suspend fun size(path: String) = unsupported()
    override suspend fun rename(from: String, to: String) = unsupported()
    override suspend fun copyFile(from: String, to: String) = unsupported()
    override suspend fun delete(path: String) = unsupported()
    override suspend fun createDirectories(path: String) = unsupported()
    override suspend fun writeEmptyFile(path: String) = unsupported()
    override fun join(parent: String, child: String) = unsupported()
}
