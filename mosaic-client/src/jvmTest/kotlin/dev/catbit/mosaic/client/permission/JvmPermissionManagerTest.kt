package dev.catbit.mosaic.client.permission

import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.test.coroutineTestCase
import kotlin.test.assertEquals
import kotlin.test.Test

class JvmPermissionManagerTest {

    @Test
    fun aDesktopAppHasEveryPermission() = coroutineTestCase {
        val results = whenever { Permissions.entries.map { JvmPermissionManager().requestPermissions(listOf(it)) } }

        then { assertEquals(Permissions.entries.map { PermissionResult.Granted }, results) }
    }
}
