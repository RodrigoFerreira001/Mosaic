package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.networking

import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.listener
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.client.test.support.TransferServer
import dev.catbit.mosaic.client.test.support.transferServer
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import dev.catbit.mosaic.test.TestCase
import kotlinx.collections.immutable.toPersistentList
import org.koin.core.module.Module
import org.koin.dsl.module
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.TestScope

/** A listener for every trigger a download fires, each named after its trigger. */
fun downloadListeners() = (
    listOf(
        listener("onStart", EventTriggers.onStart()),
        listener("onDownloadProgress", EventTriggers.onDownloadProgress()),
        listener("onDownloadFinish", EventTriggers.onDownloadFinish()),
        listener("onDownloadFailure", EventTriggers.onDownloadFailure()),
        listener("onInsufficientDiskSpace", EventTriggers.onInsufficientDiskSpace()),
        listener("onCancelled", EventTriggers.onCancelled())
    ) + outcomes()
).toPersistentList()

/** An [eventTest] over the real storage whose downloads and uploads reach a [TransferServer]. */
fun transferTest(additionalModule: Module = module { }, block: suspend TestCase<TestScope>.(EventHarness, TransferServer) -> Unit) = run {
    val server = transferServer()
    eventTest(storage = true, additionalModule = module { includes(server.module, additionalModule) }) { harness ->
        try {
            block(harness, server)
        } finally {
            server.close()
        }
    }
}

/** The outcomes in order, without the progress reports, whose number depends on the platform's buffer. */
fun EventHarness.ranWithoutProgress() = ran.filterNot { it.endsWith("Progress") }

fun EventHarness.assertProgressReachesTheEnd(id: String) {
    val progress = received.filter { it.first == id }.map { it.second as Float }
    assertEquals(1f, progress.last())
    assertEquals(progress.sorted(), progress)
    assertTrue(progress.first() > 0f, "$progress")
}
