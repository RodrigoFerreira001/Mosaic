package dev.catbit.mosaic.server.test.internal

import io.github.vinceglb.filekit.FileKit
import java.io.File
import java.nio.file.Files

internal class SessionStorage(private val applicationId: String) {

    val root: File = Files.createTempDirectory("mosaic-test-").toFile()

    val filesRoot: File get() = File(root, "files")

    fun install() {
        FileKit.init(appId = applicationId, filesDir = root, cacheDir = File(root, "cache"))
    }

    fun delete() {
        root.deleteRecursively()
    }
}
