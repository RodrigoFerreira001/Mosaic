package dev.catbit.mosaic.client.test.support

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.runComposeUiTest
import dev.catbit.mosaic.test.TestCase
import dev.catbit.mosaic.test.testCase

/** Runs [block] as a [TestCase] whose phases run on a Compose UI test. */
@OptIn(ExperimentalTestApi::class)
fun composeTestCase(block: suspend TestCase<ComposeUiTest>.() -> Unit) = runComposeUiTest { testCase(this) { block() } }


/** What [value] gives when it is composed. */
@OptIn(ExperimentalTestApi::class)
fun <T> ComposeUiTest.composing(value: @Composable () -> T): T {
    val values = mutableListOf<T>()
    setContent { values += value() }
    waitForIdle()
    return values.last()
}
