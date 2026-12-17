package dev.catbit.mosaic.client.data.data_sources.file_system

import io.github.vinceglb.filekit.FileKit
import io.github.vinceglb.filekit.databasesDir
import io.github.vinceglb.filekit.filesDir
import io.github.vinceglb.filekit.path

internal actual object StorageLayout {
    actual val filesRootPath: String get() = FileKit.filesDir.path
    actual val databasesPath: String get() = FileKit.databasesDir.path
    actual val legacyRootPath: String get() = FileKit.filesDir.path
    actual val legacyDatabasePath: String get() = FileKit.databasesDir.path
    actual val migrates: Boolean = false
}
