package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.client.ui.sdui.foundation.data_mailer.DataMailer
import dev.catbit.mosaic.core.data.schemas.event.events.data.SendDataEventSchema
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.eventTest
import dev.catbit.mosaic.client.test.support.outcomes
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTriggers
import kotlinx.collections.immutable.toPersistentList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SendDataEventTest {

    private fun send(data: Any?) = SendDataEventSchema("send", EventTriggers.onClick(), outcomes().toPersistentList(), "key", data)

    private fun EventHarness.mailed() = screen.koin.get<DataMailer>().getData("key")

    @Test
    fun theDeclaredDataIsPostedUnderTheKeyAndOnSuccessFiresWithoutData() = eventTest { harness ->
        whenever { harness.run(send(mapOf("a" to 1)), data = "ignored") }

        then {
            assertEquals(mapOf("a" to 1), harness.mailed())
            assertEquals<List<Pair<String, Any?>>>(listOf("onSuccess" to null), harness.received)
        }
    }

    @Test
    fun withoutDeclaredDataTheIncomingDataIsPosted() = eventTest { harness ->
        whenever { harness.run(send(null), data = 7) }

        then {
            assertEquals(7, harness.mailed())
            assertEquals(listOf("onSuccess"), harness.ran)
        }
    }

    @Test
    fun aLaterSendOverwritesAValueThatWasNotReadYet() = eventTest { harness ->
        whenever { harness.run(send("first"), send("second")) }

        then { assertEquals("second", harness.mailed()) }
    }

    @Test
    fun withNothingToSendOnFailureFiresWithoutDataAndIsLogged() = eventTest { harness ->
        whenever { harness.run(send(null)) }

        then {
            assertEquals(null, harness.mailed())
            assertEquals<List<Pair<String, Any?>>>(listOf("onFailure" to null), harness.received)
            assertTrue(harness.screen.logger.errors.any { "No data to send" in it }, "${harness.screen.logger.errors}")
        }
    }
}
