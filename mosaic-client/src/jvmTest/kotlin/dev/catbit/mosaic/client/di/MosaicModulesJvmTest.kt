package dev.catbit.mosaic.client.di

import dev.catbit.mosaic.client.camera.JvmCameraManager
import dev.catbit.mosaic.client.data.data_sources.file_system.StorageLocations
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.permission.JvmPermissionManager
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.okhttp.OkHttpEngine
import io.ktor.client.HttpClient
import kotlinx.coroutines.test.runTest
import org.koin.core.qualifier.named
import java.io.File
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class MosaicModulesJvmTest : PlatformUiTest() {

    @Test
    fun theGraphTalksToTheSystemThroughTheDesktopImplementations() = runTest {
        withTestStorage {
            testCase(this) {
                val (engine, permissions, camera) = whenever { Triple(get<HttpClient>().engine, get<PermissionManager>(), get<CameraManager>()) }

                then {
                    assertIs<OkHttpEngine>(engine)
                    assertIs<JvmPermissionManager>(permissions)
                    assertIs<JvmCameraManager>(camera)
                }
            }
        }
    }

    @Test
    fun theDatabaseIsAFileOfTheDatabasesFolderNamedAfterTheApplicationId() = runTest {
        withTestStorage {
            testCase(this) {
                whenever { get<MosaicRepository>().savePlainData("a", "1") }

                then { assertTrue(File(StorageLocations.ofPlatform().databasesDir, "${get<String>(named("APPLICATION_ID"))}_database.db").isFile) }
            }
        }
    }
}
