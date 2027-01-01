package dev.catbit.mosaic.client.permission

import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.test.coroutineTestCase
import kotlin.test.assertEquals
import kotlin.test.Test

/** The other permissions need the prompt of a real app: iOS ends a process without a usage description. */
class IOSPermissionManagerTest {

    @Test
    fun theStorageOfTheAppNeedsNoPrompt() = coroutineTestCase {
        val result = whenever { IOSPermissionManager().requestPermissions(listOf(Permissions.STORAGE)) }

        then { assertEquals(PermissionResult.Granted, result) }
    }
}
