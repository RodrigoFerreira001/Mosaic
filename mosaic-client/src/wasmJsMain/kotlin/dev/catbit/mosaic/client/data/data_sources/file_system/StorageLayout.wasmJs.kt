package dev.catbit.mosaic.client.data.data_sources.file_system

internal actual object StorageLayout {
    actual val filesRootPath: String = "files"
    actual val databasesPath: String = "databases"
    actual val legacyRootPath: String = ""
    actual val legacyDatabasePath: String = ""
    actual val migrates: Boolean = true
}
