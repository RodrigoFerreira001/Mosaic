package dev.catbit.mosaic.client.test

import dev.catbit.mosaic.client.test.support.countPendingFetches

actual abstract class PlatformUiTest actual constructor() {
    init {
        countPendingFetches()
    }
}
