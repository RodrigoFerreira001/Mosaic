package dev.catbit.mosaic.client.permission

import android.Manifest.permission.ACCESS_COARSE_LOCATION
import android.Manifest.permission.ACCESS_FINE_LOCATION
import android.Manifest.permission.CAMERA
import android.Manifest.permission.POST_NOTIFICATIONS
import android.Manifest.permission.READ_CONTACTS
import android.Manifest.permission.READ_EXTERNAL_STORAGE
import android.Manifest.permission.READ_MEDIA_IMAGES
import android.Manifest.permission.READ_MEDIA_VIDEO
import android.Manifest.permission.RECORD_AUDIO
import android.Manifest.permission.WRITE_EXTERNAL_STORAGE
import android.content.pm.PackageManager.PERMISSION_DENIED
import android.content.pm.PackageManager.PERMISSION_GRANTED
import androidx.activity.ComponentActivity
import dev.catbit.mosaic.client.test.PlatformUiTest
import dev.catbit.mosaic.client.test.support.hostActivity
import dev.catbit.mosaic.client.test.support.idleMainLooper
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.test.coroutineTestCase
import dev.catbit.mosaic.test.TestCase
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.test.TestScope
import org.robolectric.annotation.Config
import org.robolectric.Shadows.shadowOf
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.Test

class AndroidPermissionManagerTest : PlatformUiTest() {

    private val activity: ComponentActivity by lazy { hostActivity() }

    private val asked get() = shadowOf(activity).lastRequestedPermission

    /** Asks for [permissions] and answers the system's prompt, granting only what is in [granted]. */
    private suspend fun TestScope.request(vararg permissions: Permissions, granted: Set<String>): PermissionResult {
        val result = async(start = CoroutineStart.UNDISPATCHED) { AndroidPermissionManager { activity }.requestPermissions(permissions.toList()) }
        idleMainLooper()
        asked?.let { prompt ->
            val answers = prompt.requestedPermissions.map { if (it in granted) PERMISSION_GRANTED else PERMISSION_DENIED }
            activity.onRequestPermissionsResult(prompt.requestCode, prompt.requestedPermissions, answers.toIntArray())
            idleMainLooper()
        }
        return result.await()
    }

    private suspend fun TestCase<TestScope>.eachAsksFor(system: Map<Permissions, List<String>>) = forEachCase(system) { (permission, permissions) ->
        val result = whenever { request(permission, granted = permissions.toSet()) }

        then {
            assertEquals(permissions, asked.requestedPermissions.toList())
            assertEquals(PermissionResult.Granted, result)
        }
    }

    @Test
    fun eachPermissionAsksTheSystemForItsOwn() = coroutineTestCase {
        eachAsksFor(
            mapOf(
                Permissions.CAMERA to listOf(CAMERA),
                Permissions.MICROPHONE to listOf(RECORD_AUDIO),
                Permissions.LOCATION to listOf(ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION),
                Permissions.CONTACTS to listOf(READ_CONTACTS),
                Permissions.NOTIFICATION to listOf(POST_NOTIFICATIONS),
                Permissions.GALLERY to listOf(READ_MEDIA_IMAGES, READ_MEDIA_VIDEO)
            )
        )
    }

    @Test
    @Config(sdk = [28])
    fun anOlderSystemIsAskedForThePermissionsItHas() = coroutineTestCase {
        eachAsksFor(mapOf(Permissions.GALLERY to listOf(READ_EXTERNAL_STORAGE), Permissions.STORAGE to listOf(WRITE_EXTERNAL_STORAGE)))
    }

    @Test
    fun storageNeedsNoPermissionInANewerSystem() = coroutineTestCase {
        val result = whenever { request(Permissions.STORAGE, granted = emptySet()) }

        then {
            assertEquals(PermissionResult.Granted, result)
            assertNull(asked)
        }
    }

    @Test
    @Config(sdk = [28])
    fun notificationsNeedNoPermissionInAnOlderSystem() = coroutineTestCase {
        val result = whenever { request(Permissions.NOTIFICATION, granted = emptySet()) }

        then {
            assertEquals(PermissionResult.Granted, result)
            assertNull(asked)
        }
    }

    @Test
    fun severalPermissionsAreAskedForTogetherAndOneRefusalDeniesThemAll() = coroutineTestCase {
        val result = whenever { request(Permissions.CAMERA, Permissions.MICROPHONE, granted = setOf(CAMERA)) }

        then {
            assertEquals(listOf(CAMERA, RECORD_AUDIO), asked.requestedPermissions.toList())
            assertEquals(PermissionResult.Denied, result)
        }
    }

    @Test
    fun aRefusalTheSystemWantsExplainedIsARationale() = coroutineTestCase {
        given { shadowOf(activity.packageManager).setShouldShowRequestPermissionRationale(CAMERA, true) }

        val result = whenever { request(Permissions.CAMERA, granted = emptySet()) }

        then { assertEquals(PermissionResult.Rationale, result) }
    }
}
