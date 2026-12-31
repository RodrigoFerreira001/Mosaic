package dev.catbit.mosaic.test

import kotlinx.coroutines.test.TestResult
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * Runs [block] as a [TestCase] whose phases may suspend, in the virtual time of [runTest]. The test has to
 * return the result: in the browser the test only runs if its promise reaches the test framework.
 */
fun coroutineTestCase(
    context: CoroutineContext = EmptyCoroutineContext,
    block: suspend TestCase<TestScope>.() -> Unit
): TestResult = runTest(context) { testCase(this) { block() } }
