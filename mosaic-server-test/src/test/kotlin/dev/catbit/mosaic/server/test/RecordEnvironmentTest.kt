package dev.catbit.mosaic.server.test

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecordEnvironmentTest {

    @Test
    fun `MOSAIC_RECORD=true in the environment turns record mode on without the system property`() {
        assertEquals("true", System.getenv(GoldenConfig.RECORD_ENVIRONMENT))
        assertNull(System.getProperty(GoldenConfig.RECORD_PROPERTY))

        assertTrue(GoldenConfig().record)
    }
}
