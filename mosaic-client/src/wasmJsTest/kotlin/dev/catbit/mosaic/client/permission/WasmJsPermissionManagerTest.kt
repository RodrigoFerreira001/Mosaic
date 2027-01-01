@file:OptIn(ExperimentalWasmJsInterop::class)

package dev.catbit.mosaic.client.permission

import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.test.coroutineTestCase
import kotlin.test.AfterTest
import kotlin.test.assertEquals
import kotlin.test.BeforeTest
import kotlin.test.Test

@JsFun("""() => {
    const asked = window.__mosaicAsked = { log: [], allowed: true };
    const define = (target, name, value) => Object.defineProperty(target, name, { configurable: true, value });
    define(navigator, 'mediaDevices', { getUserMedia: (wanted) => {
        asked.log.push('media video=' + wanted.video + ' audio=' + wanted.audio);
        return asked.allowed ? Promise.resolve({ getTracks: () => [{ stop: () => asked.log.push('stopped') }] }) : Promise.reject(new Error('refused'));
    } });
    define(navigator, 'geolocation', { getCurrentPosition: (ok, refused) => {
        asked.log.push('location');
        asked.allowed ? ok({}) : refused(new Error('refused'));
    } });
    asked.request = Notification.requestPermission;
    Notification.requestPermission = () => {
        asked.log.push('notification');
        return Promise.resolve(asked.allowed ? 'granted' : 'denied');
    };
}""")
private external fun replaceThePrompts()

@JsFun("() => { delete navigator.mediaDevices; delete navigator.geolocation; Notification.requestPermission = window.__mosaicAsked.request; }")
private external fun restoreThePrompts()

@JsFun("(allowed) => { window.__mosaicAsked.allowed = allowed; window.__mosaicAsked.log = []; }")
private external fun answer(allowed: Boolean)

@JsFun("() => window.__mosaicAsked.log.join()")
private external fun asked(): String

class WasmJsPermissionManagerTest {

    @BeforeTest
    fun replace() = replaceThePrompts()

    @AfterTest
    fun restore() = restoreThePrompts()

    private suspend fun request(vararg permissions: Permissions) = WasmJsPermissionManager().requestPermissions(permissions.toList())

    @Test
    fun eachPermissionAsksTheBrowserForItsOwnDevice() = coroutineTestCase {
        val prompts = given {
            mapOf(
                Permissions.CAMERA to "media video=true audio=false",
                Permissions.MICROPHONE to "media video=false audio=true",
                Permissions.LOCATION to "location",
                Permissions.NOTIFICATION to "notification"
            )
        }

        forEachCase(prompts) { (permission, prompt) ->
            case("allowed") {
                given { answer(allowed = true) }

                val result = whenever { request(permission) }

                then {
                    assertEquals(PermissionResult.Granted, result)
                    assertEquals(prompt, asked().removeSuffix(",stopped"))
                }
            }

            case("refused") {
                given { answer(allowed = false) }

                val result = whenever { request(permission) }

                then { assertEquals(PermissionResult.Denied, result) }
            }
        }
    }

    @Test
    fun theCameraOpenedToAskIsTurnedOffAgain() = coroutineTestCase {
        given { answer(allowed = true) }

        whenever { request(Permissions.CAMERA) }

        then { assertEquals("stopped", asked().substringAfterLast(',')) }
    }

    @Test
    fun whatTheBrowserHasNoPromptForIsAllowed() = coroutineTestCase {
        given { answer(allowed = false) }

        val result = whenever { request(Permissions.GALLERY, Permissions.STORAGE, Permissions.CONTACTS) }

        then { assertEquals(PermissionResult.Granted to "", result to asked()) }
    }

    @Test
    fun theFirstRefusalEndsTheRequest() = coroutineTestCase {
        given { answer(allowed = false) }

        val result = whenever { request(Permissions.NOTIFICATION, Permissions.LOCATION) }

        then { assertEquals(PermissionResult.Denied to "notification", result to asked()) }
    }
}
