package dev.catbit.mosaic.client.device

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.persistentListOf
import org.junit.runner.RunWith
import kotlin.test.Test

@RunWith(AndroidJUnit4::class)
class PermissionDeviceTest {

    private fun ask(permission: Permissions) = RequestPermissionEventSchema(
        id = "ask",
        trigger = EventTriggers.onClick(),
        events = persistentListOf(
            ends("acquired", EventTriggers.onPermissionsAcquired()),
            ends("denied", EventTriggers.onPermissionsDenied()),
            ends("rationale", EventTriggers.onPermissionRationale())
        ),
        permissions = persistentListOf(permission)
    )

    private val prompt = "com.android.permissioncontroller:id"

    @Test
    fun allowingThePromptAcquiresThePermission() = deviceTest(event = { ask(Permissions.CONTACTS) }) {
        given { tapButton() }

        whenever { tap(By.res("$prompt/permission_allow_button")) }

        then { assertEnds("acquired") }
    }

    @Test
    fun refusingThePromptForTheFirstTimeAsksForARationale() = deviceTest(event = { ask(Permissions.MICROPHONE) }) {
        given { tapButton() }

        whenever { tap(By.res("$prompt/permission_deny_button")) }

        then { assertEnds("rationale") }
    }
}
