package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.path

internal actual object StorageLayout {
    actual val legacyRootPath: String get() = FileKit.filesDir.path
    actual val filesRootPath: String get() = "$legacyRootPath/files"
    actual val databasesPath: String get() = "$legacyRootPath/databases"
    actual val legacyDatabasePath: String get() = System.getProperty("user.dir")
    actual val migrates: Boolean = true
}
