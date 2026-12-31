package dev.catbit.mosaic.test

/** What [block] throws, or `null` when it ends normally, so that `whenever` can act and `then` can verify the failure. */
inline fun failureOf(block: () -> Unit): Throwable? = runCatching(block).exceptionOrNull()
