package dev.catbit.mosaic.client.extensions

import dev.catbit.mosaic.test.testCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MutableStateFlowExtensionsTest {

    @Test
    fun updateAsChangesAValueAndLeavesNullAlone() = testCase {
        val text: MutableStateFlow<*> = given { MutableStateFlow("a") }
        val nothing: MutableStateFlow<*> = given { MutableStateFlow<String?>(null) }

        whenever { listOf(text, nothing).forEach { it.updateAs<String> { this + "b" } } }

        then {
            assertEquals("ab", text.like<String>())
            assertNull(nothing.like<String?>())
        }
    }
}
