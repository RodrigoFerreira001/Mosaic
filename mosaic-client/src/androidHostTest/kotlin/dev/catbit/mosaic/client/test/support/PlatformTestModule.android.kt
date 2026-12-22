package dev.catbit.mosaic.client.test.support

import android.content.Context
import org.koin.core.module.Module
import org.koin.dsl.module
import org.robolectric.RuntimeEnvironment

actual val platformTestModule: Module = module {
    single<Context> { RuntimeEnvironment.getApplication() }
}
