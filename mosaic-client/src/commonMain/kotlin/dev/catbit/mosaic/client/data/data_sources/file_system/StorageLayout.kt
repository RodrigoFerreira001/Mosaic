package dev.catbit.mosaic.client.data.data_sources.file_system

/**
 * Where the client keeps its two kinds of private storage, as sibling directories: [filesRootPath]
 * holds the files written by file events (the root `/` of those events) and [databasesPath] holds the
 * local database, which no file event can reach. [legacyRootPath] is the directory that used to hold
 * the files and [legacyDatabasePath] the one that held the database, and [migrates] says whether this platform ever had that shared layout.
 *
 * On the web the three paths are names inside the origin's private file system, not absolute paths.
 */
internal expect object StorageLayout {
    val filesRootPath: String
    val databasesPath: String
    val legacyRootPath: String
    val legacyDatabasePath: String
    val migrates: Boolean
}
