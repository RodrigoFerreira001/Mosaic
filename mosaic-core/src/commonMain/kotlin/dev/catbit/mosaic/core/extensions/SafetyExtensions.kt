package dev.catbit.mosaic.core.extensions

import kotlin.coroutines.cancellation.CancellationException
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract

/**
 * Runs [block], routing any thrown [Throwable] to [onError] instead of letting it propagate — the
 * standard try/catch idiom every built-in `EventRunner`'s real work is wrapped in, so a runner's own
 * failure always turns into that event's own `onFailure` trigger rather than crashing the caller.
 *
 * A [CancellationException] is rethrown instead: it means the coroutine running [block] was
 * cancelled (a `CancelEvents`, a screen leaving the back stack), and catching it would let the rest
 * of the cancelled work go on.
 *
 * @param onError called with the thrown value, if [block] throws. Defaults to swallowing silently.
 * @param block the work to run, at most once.
 */
@OptIn(ExperimentalContracts::class)
inline fun runSafely(
    onError: (Throwable) -> Unit = {},
    block: () -> Unit,
) {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
    }

    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        onError(e)
    }
}