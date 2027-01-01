package dev.catbit.mosaic.client.test.support

import androidx.room3.useReaderConnection
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.MosaicFileSystem
import dev.catbit.mosaic.client.data.data_sources.file_system.StorageMigration
import org.koin.core.Koin
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import kotlin.random.Random

/**
 * Runs [block] with the client's real graph over the real platform storage: a database of its own
 * (named after a fresh application id) and an empty files root, reached only after the storage
 * migration has run, as the app does at startup. Like `MosaicApplication`, the graph is the global Koin context, which
 * platform code such as Android's `Platform` reads. The database is closed and the context stopped
 * afterwards.
 */
suspend fun withTestStorage(
    logger: RecordingLogger = RecordingLogger(),
    appVersion: String? = null,
    additionalModule: org.koin.core.module.Module = org.koin.dsl.module { },
    block: suspend Koin.() -> Unit
) {
    val application = mosaicTestKoin(
        logger = logger,
        appVersion = appVersion,
        applicationId = "test${Random.nextLong().toULong()}",
        additionalModule = additionalModule
    )
    startKoin(application)
    val koin = application.koin
    try {
        koin.get<StorageMigration>().run()
        koin.get<MosaicFileSystem>().deleteFile("")
        koin.block()
    } finally {
        try {
            koin.getOrNull<MosaicRoomDatabase>()?.closeWhenIdle()
        } finally {
            stopKoin()
        }
    }
}

/**
 * Closes the database once the work Room still owes it is done. After every write Room refreshes its
 * invalidation tracker in the background, and on the web `close()` spins on the only thread until
 * that refresh ends, which then can never happen. The web pool has a single connection, so taking it
 * waits for the refresh to let it go.
 */
suspend fun MosaicRoomDatabase.closeWhenIdle() {
    useReaderConnection { }
    close()
}
