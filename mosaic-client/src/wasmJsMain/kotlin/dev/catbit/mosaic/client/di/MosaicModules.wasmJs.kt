package dev.catbit.mosaic.client.di

import androidx.room3.Room
import androidx.sqlite.driver.web.WebWorkerSQLiteDriver
import dev.catbit.mosaic.client.camera.WasmJsCameraManager
import dev.catbit.mosaic.client.data.data_sources.database.MosaicRoomDatabase
import dev.catbit.mosaic.client.data.data_sources.file_system.StorageMigration
import dev.catbit.mosaic.client.permission.WasmJsPermissionManager
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.SessionStorageNavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.core.domain.base.IO
import io.ktor.client.HttpClient
import io.ktor.client.engine.js.Js
import kotlinx.coroutines.Dispatchers
import org.koin.core.module.dsl.onClose
import org.koin.core.module.dsl.withOptions
import org.koin.core.qualifier.named
import org.koin.dsl.module
import org.w3c.dom.Worker

@OptIn(ExperimentalWasmJsInterop::class)
internal actual val platformModule = module {
    single<HttpClient> { HttpClient(Js) }

    single<PermissionManager> { WasmJsPermissionManager() }

    single<NavigationStateStore> { SessionStorageNavigationStateStore(get(named("APPLICATION_ID"))) }

    single<CameraManager> { WasmJsCameraManager() }

    single<Worker>(named(SQLITE_WORKER)) { jsWorker() } withOptions { onClose { it?.terminate() } }

    single<MosaicRoomDatabase> {

        Room.databaseBuilder<MosaicRoomDatabase>(name = get<StorageMigration>().databasePath())
            .setDriver(WebWorkerSQLiteDriver(get(named(SQLITE_WORKER))))
            .setQueryCoroutineContext(Dispatchers.IO)
            .build()
    }
}

private const val SQLITE_WORKER = "SQLITE_WORKER"

@OptIn(ExperimentalWasmJsInterop::class)
private fun jsWorker(): Worker =
    js("""new Worker(new URL("@catbit.dev/sqlite-wasm-worker/worker.js", import.meta.url))""")