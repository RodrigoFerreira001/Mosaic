package dev.catbit.mosaic.test

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * A test in three phases: [given] sets the initial state up, [whenever] does the one thing under test and
 * [then] verifies what came out of it. Each phase runs where it is written and returns its value, so a phase
 * hands what it made to the next one: `val tile = whenever { build { Button() } }`.
 *
 * [given] is optional and may be repeated. [whenever] and [then] are required, once each and in this order;
 * [testCase] fails the test otherwise. A table of cases goes through [forEachCase], where each row has its
 * own phases.
 *
 * [S] is what the phases run on, such as a coroutine scope or a screen. Outside of a phase it is not in scope.
 */
class TestCase<S>(@PublishedApi internal val scope: S) {

    @PublishedApi
    internal var acted = false

    @PublishedApi
    internal var verified = false

    @PublishedApi
    internal var rows = 0

    /** Sets up what the case starts from. A check here is about the starting point, never about the outcome. */
    @OptIn(ExperimentalContracts::class)
    inline fun <T> given(block: S.() -> T): T {
        contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
        check(!acted) { "given comes before whenever" }
        return scope.block()
    }

    /** Does the one thing under test and returns what it gave back. */
    @OptIn(ExperimentalContracts::class)
    inline fun <T> whenever(block: S.() -> T): T {
        contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
        check(!acted) { "A test has one whenever; write another test for another action" }
        check(rows == 0) { "The action of a table goes inside forEachCase" }
        acted = true
        return scope.block()
    }

    /** Same as [whenever], with [input] as the receiver of [block]. */
    @OptIn(ExperimentalContracts::class)
    inline fun <I, T> whenever(input: I, block: I.() -> T): T {
        contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
        return whenever { input.block() }
    }

    /** Verifies the outcome. After a [forEachCase], verifies what the whole table left behind. */
    @OptIn(ExperimentalContracts::class)
    inline fun then(block: S.() -> Unit) {
        contract { callsInPlace(block, InvocationKind.EXACTLY_ONCE) }
        if (!acted && rows == 0) throw NotImplementedError("You need to implement whenever")
        check(!verified) { "A test has one then" }
        verified = true
        scope.block()
    }

    /** Runs the three phases of [case] for every row of [table]. A failure tells the row it is about. */
    inline fun <R> forEachCase(table: Iterable<R>, case: TestCase<S>.(R) -> Unit) {
        check(!acted) { "forEachCase comes before whenever" }
        for (row in table) {
            rows++
            try {
                TestCase(scope).apply { case(row) }.complete()
            } catch (failure: AssertionError) {
                throw AssertionError("Case $row: ${failure.message}", failure)
            }
        }
        check(rows > 0) { "The table has no cases" }
    }

    /** Same as the other [forEachCase], with a table from each input to what is expected of it. */
    inline fun <K, V> forEachCase(table: Map<K, V>, case: TestCase<S>.(Map.Entry<K, V>) -> Unit) = forEachCase(table.entries, case)

    /**
     * Runs one of the cases of a check that many tests share, with its own phases. A failure tells its [name].
     * It starts from what the cases before it left. A test of its own reads better when nothing else shares it.
     */
    inline fun case(name: String, block: TestCase<S>.() -> Unit) = forEachCase(listOf(name)) { block() }

    @PublishedApi
    internal fun complete() {
        if (rows > 0) return
        if (!acted) throw NotImplementedError("You need to implement whenever")
        if (!verified) throw NotImplementedError("You need to implement then")
    }
}

/** Runs [block] as a [TestCase] whose phases run on [scope]. This is what a test harness is built on. */
inline fun <S> testCase(scope: S, block: TestCase<S>.() -> Unit) = TestCase(scope).apply(block).complete()

/** Runs [block] as a [TestCase]. For code that suspends, use [coroutineTestCase]. */
inline fun testCase(block: TestCase<Unit>.() -> Unit) = testCase(Unit, block)
