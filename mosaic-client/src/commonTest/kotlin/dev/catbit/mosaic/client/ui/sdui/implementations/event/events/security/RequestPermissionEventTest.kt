package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.security

import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionManager
import dev.catbit.mosaic.client.ui.sdui.foundation.permission.PermissionResult
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema
import dev.catbit.mosaic.core.data.schemas.event.events.security.RequestPermissionEventSchema.Permissions
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertEquals

private class AnsweringPermissionManager(private val result: PermissionResult) : PermissionManager {
    val requests = mutableListOf<List<Permissions>>()

    override suspend fun requestPermissions(permissions: List<Permissions>): PermissionResult {
        requests += permissions
        return result
    }
}

class RequestPermissionEventTest {

    private val request = RequestPermissionEventSchema(
        "request",
        EventTriggers.onClick(),
        (
            listOf(
                listener("acquired", EventTriggers.onPermissionsAcquired()),
                listener("denied", EventTriggers.onPermissionsDenied()),
                listener("rationale", EventTriggers.onPermissionRationale())
            ) + outcomes()
        ).toPersistentList(),
        listOf(Permissions.CAMERA, Permissions.LOCATION, Permissions.CONTACTS).toPersistentList()
    )

    private fun answering(result: PermissionResult, block: (AnsweringPermissionManager, List<Pair<String, Any?>>) -> Unit) = run {
        val manager = AnsweringPermissionManager(result)
        eventTest(additionalModule = module { single<PermissionManager> { manager } }) { harness ->
            harness.run(request, data = "ignored")
            block(manager, harness.received)
        }
    }

    @Test
    fun theListedPermissionsAreAskedForInOneRequest() = answering(PermissionResult.Granted) { manager, _ ->
        assertEquals(listOf(listOf(Permissions.CAMERA, Permissions.LOCATION, Permissions.CONTACTS)), manager.requests)
    }

    @Test
    fun grantedFiresOnPermissionsAcquiredThenOnSuccessWithoutData() = answering(PermissionResult.Granted) { _, received ->
        assertEquals<List<Pair<String, Any?>>>(listOf("acquired" to null, "onSuccess" to null), received)
    }

    @Test
    fun deniedFiresOnPermissionsDeniedThenOnFailureWithoutData() = answering(PermissionResult.Denied) { _, received ->
        assertEquals<List<Pair<String, Any?>>>(listOf("denied" to null, "onFailure" to null), received)
    }

    @Test
    fun aRationaleFiresOnlyOnPermissionRationaleWithoutData() = answering(PermissionResult.Rationale) { _, received ->
        assertEquals<List<Pair<String, Any?>>>(listOf("rationale" to null), received)
    }
}
