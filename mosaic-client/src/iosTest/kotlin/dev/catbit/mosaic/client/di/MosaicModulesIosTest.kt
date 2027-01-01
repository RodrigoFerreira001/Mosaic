package dev.catbit.mosaic.client.di

import dev.catbit.mosaic.client.data.data_sources.file_system.StorageLocations
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.client.camera.IOSCameraManager
import dev.catbit.mosaic.client.permission.IOSPermissionManager
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.darwin.DarwinClientEngineConfig
import io.ktor.client.HttpClient
import kotlinx.coroutines.test.runTest
import org.koin.core.qualifier.named
import platform.Foundation.NSFileManager
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlin.test.Test

class MosaicModulesIosTest {

    @Test
    fun theGraphTalksToTheSystemThroughTheIosImplementations() = runTest {
        withTestStorage {
            testCase(this) {
                val (engine, permissions, camera) = whenever { Triple(get<HttpClient>().engine.config, get<PermissionManager>(), get<CameraManager>()) }

                then {
                    assertIs<DarwinClientEngineConfig>(engine)
                    assertIs<IOSPermissionManager>(permissions)
                    assertIs<IOSCameraManager>(camera)
                }
            }
        }
    }

    @Test
    fun theDatabaseIsAFileOfTheDatabasesFolderNamedAfterTheApplicationId() = runTest {
        withTestStorage {
            testCase(this) {
                whenever { get<MosaicRepository>().savePlainData("a", "1") }

                then {
                    val path = "${StorageLocations.ofPlatform().databasesDir}/${get<String>(named("APPLICATION_ID"))}_database.db"
                    assertTrue(NSFileManager.defaultManager.fileExistsAtPath(path), path)
                }
            }
        }
    }
}
