package dev.catbit.mosaic.client.ui.sdui.foundation.data_mailer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DataMailerTest {

    @Test
    fun aValueIsReadOnceUnderItsKey() {
        val mailer = DataMailer()

        mailer.sendData("greeting", "hello")
        mailer.sendData("count", 3)

        assertEquals("hello", mailer.getData("greeting"))
        assertNull(mailer.getData("greeting"))
        assertEquals(3, mailer.getData("count"))
        assertNull(mailer.getData("never sent"))
    }

    @Test
    fun aNewValueReplacesOneNotYetRead() {
        val mailer = DataMailer()

        mailer.sendData("greeting", "hello")
        mailer.sendData("greeting", "bye")

        assertEquals("bye", mailer.getData("greeting"))
        assertNull(mailer.getData("greeting"))
    }
}
