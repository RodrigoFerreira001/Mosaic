package dev.catbit.mosaic.test

import kotlinx.coroutines.delay
import kotlinx.coroutines.test.currentTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class TestCaseTest {

    @Test
    fun thePhasesRunInOrderAndHandTheirValuesOver() = testCase {
        val log = given { mutableListOf<String>() }

        whenever {
            testCase {
                val start = given { 1.also { log += "given" } }
                val end = whenever { (start + 1).also { log += "whenever" } }
                then { log += "then $end" }
            }
        }

        then { assertEquals(listOf("given", "whenever", "then 2"), log) }
    }

    @Test
    fun aMissingPhaseFailsNamingIt() = testCase {
        val incomplete = given {
            mapOf<String, TestCase<Unit>.() -> Unit>(
                "You need to implement whenever" to { given { } },
                "You need to implement then" to { whenever { } }
            )
        }

        forEachCase(incomplete) { (message, body) ->
            val failure = whenever { failureOf { testCase { body() } } }

            then { assertEquals(message, assertIs<NotImplementedError>(failure).message) }
        }
    }

    @Test
    fun aPhaseOutOfItsPlaceFails() = testCase {
        val misplaced = given {
            mapOf<String, TestCase<Unit>.() -> Unit>(
                "given comes before whenever" to { whenever { }; given { } },
                "A test has one whenever; write another test for another action" to { whenever { }; whenever { } },
                "A test has one then" to { whenever { }; then { }; then { } },
                "The table has no cases" to { forEachCase(emptyList<Int>()) { } },
                "The action of a table goes inside forEachCase" to { forEachCase(listOf(1)) { whenever { }; then { } }; whenever { } }
            )
        }

        forEachCase(misplaced) { (message, body) ->
            val failure = whenever { failureOf { testCase { body() } } }

            then { assertEquals(message, assertIs<IllegalStateException>(failure).message) }
        }
    }

    @Test
    fun aVerificationBeforeTheActionFails() = testCase {
        val failure = whenever { failureOf { testCase { then { } } } }

        then { assertEquals("You need to implement whenever", assertIs<NotImplementedError>(failure).message) }
    }

    @Test
    fun aFailureInATableTellsItsCase() = testCase {
        val table = given {
            {
                testCase {
                    forEachCase(listOf("a", "b")) { row ->
                        val shown = whenever { row }
                        then { assertEquals("a", shown, "wrong letter") }
                    }
                }
            }
        }

        val failure = whenever { failureOf { table() } }

        then { assertEquals(true, assertIs<AssertionError>(failure).message?.startsWith("Case b: wrong letter"), failure.message) }
    }

    @Test
    fun everyRowOfATableMustVerify() = testCase {
        val failure = whenever { failureOf { testCase { forEachCase(listOf(1)) { whenever { } } } } }

        then { assertEquals("You need to implement then", assertIs<NotImplementedError>(failure).message) }
    }

    @Test
    fun anInputIsTheReceiverOfTheAction() = testCase {
        val length = whenever("four") { length }

        then { assertEquals(4, length) }
    }

    @Test
    fun aSuspendingTestRunsInVirtualTime() = coroutineTestCase {
        given { delay(1_000) }

        whenever { delay(60_000) }

        then { assertEquals(61_000, currentTime) }
    }
}
