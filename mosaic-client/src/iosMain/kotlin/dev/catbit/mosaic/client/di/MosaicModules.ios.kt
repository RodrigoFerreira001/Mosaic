package dev.catbit.mosaic.client.di

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import dev.catbit.mosaic.client.camera.IOSCameraManager
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.StorageMigration
import dev.catbit.mosaic.client.permission.IOSPermissionManager
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.core.domain.base.IO
import io.ktor.client.HttpClient
import io.ktor.client.engine.darwin.Darwin
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.koin.dsl.module

@OptIn(DelicateCoroutinesApi::class, ExperimentalCoroutinesApi::class)
internal actual val platformModule = module {
    single<HttpClient> { HttpClient(Darwin) }

    single<PermissionManager> { IOSPermissionManager() }

    single<CameraManager> { IOSCameraManager() }

    single<MosaicRoomDatabase> {
        Room.databaseBuilder<MosaicRoomDatabase>(name = get<StorageMigration>().databasePath())
            .setDriver(BundledSQLiteDriver())
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}
