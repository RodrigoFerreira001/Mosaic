package dev.catbit.mosaic.client.di

import dev.catbit.mosaic.client.camera.WasmJsCameraManager
import dev.catbit.mosaic.client.data.data_sources.file_system.createStorageBackend
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.permission.WasmJsPermissionManager
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.SessionStorageNavigationStateStore
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.test.runTest
import org.koin.core.qualifier.named
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class MosaicModulesWasmJsTest {

    @Test
    fun theGraphTalksToTheBrowserThroughTheWebImplementations() = runTest {
        withTestStorage {
            testCase(this) {
                val (permissions, camera, store) = whenever { Triple(get<PermissionManager>(), get<CameraManager>(), get<NavigationStateStore>()) }

                then {
                    assertIs<WasmJsPermissionManager>(permissions)
                    assertIs<WasmJsCameraManager>(camera)
                    assertIs<SessionStorageNavigationStateStore>(store)
                }
            }
        }
    }

    @Test
    fun theDatabaseIsAFileOfTheDatabasesFolderNamedAfterTheApplicationId() = runTest {
        withTestStorage {
            testCase(this) {
                whenever { get<MosaicRepository>().savePlainData("a", "1") }

                then { assertTrue(createStorageBackend().exists("databases/${get<String>(named("APPLICATION_ID"))}_database.db")) }
            }
        }
    }
}
