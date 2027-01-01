package dev.catbit.mosaic.client.di

import dev.catbit.mosaic.client.camera.AndroidCameraManager
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.permission.AndroidPermissionManager
import dev.catbit.mosaic.client.application.ActivityHolder
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.client.test.support.idleMainLooper
import dev.catbit.mosaic.client.test.support.withTestStorage
import dev.catbit.mosaic.client.ui.sdui.foundation.camera.CameraManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.test.testCase
import io.ktor.client.engine.okhttp.OkHttpEngine
import io.ktor.client.HttpClient
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.koin.core.qualifier.named
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.test.Test

class MosaicModulesAndroidTest : PlatformUiTest() {

    @AfterTest
    fun release() = ActivityHolder.release()

    @Test
    fun theGraphTalksToTheSystemThroughTheActivityShownNow() = runTest {
        withTestStorage {
            testCase(this) {
                val activity = given { hostActivity().also(ActivityHolder::provideActivity) }

                case("permissions") {
                    val pending = whenever {
                        launch(start = CoroutineStart.UNDISPATCHED) { get<PermissionManager>().requestPermissions(listOf(Permissions.CAMERA)) }
                            .also { idleMainLooper() }
                    }

                    then {
                        assertIs<AndroidPermissionManager>(get<PermissionManager>())
                        assertEquals(listOf(android.Manifest.permission.CAMERA), shadowOf(activity).lastRequestedPermission.requestedPermissions.toList())
                        pending.cancel()
                    }
                }

                case("camera") {
                    val pending = whenever { launch(start = CoroutineStart.UNDISPATCHED) { get<CameraManager>().takePicture() } }

                    then {
                        assertIs<AndroidCameraManager>(get<CameraManager>())
                        assertNotNull(shadowOf(activity).nextStartedActivityForResult)
                        pending.cancel()
                    }
                }
            }
        }
    }

    @Test
    fun requestsGoThroughOkHttp() = runTest {
        withTestStorage {
            testCase(this) {
                val engine = whenever { get<HttpClient>().engine }

                then { assertIs<OkHttpEngine>(engine) }
            }
        }
    }

    @Test
    fun theDatabaseIsAFileOfTheAppNamedAfterTheApplicationId() = runTest {
        withTestStorage {
            testCase(this) {
                whenever { get<MosaicRepository>().savePlainData("a", "1") }

                then { assertTrue(RuntimeEnvironment.getApplication().getDatabasePath("${get<String>(named("APPLICATION_ID"))}_database.db").isFile) }
            }
        }
    }
}
