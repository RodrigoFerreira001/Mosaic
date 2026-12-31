package dev.catbit.mosaic.client.ui.sdui.foundation.data_mailer

import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataMailerTest {

    @Test
    fun aValueIsReadOnceUnderItsKey() = testCase {
        val mailer = given { DataMailer() }

        whenever {
            mailer.sendData("greeting", "hello")
            mailer.sendData("count", 3)
        }

        then {
            assertEquals("hello", mailer.getData("greeting"))
            assertNull(mailer.getData("greeting"))
            assertEquals(3, mailer.getData("count"))
            assertNull(mailer.getData("never sent"))
        }
    }

    @Test
    fun aNewValueReplacesOneNotYetRead() = testCase {
        val mailer = given { DataMailer() }

        whenever {
            mailer.sendData("greeting", "hello")
            mailer.sendData("greeting", "bye")
        }

        then {
            assertEquals("bye", mailer.getData("greeting"))
            assertNull(mailer.getData("greeting"))
        }
    }
}
