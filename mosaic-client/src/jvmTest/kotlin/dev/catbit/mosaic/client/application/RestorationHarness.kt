package dev.catbit.mosaic.client.application

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import org.koin.core.context.stopKoin
import org.koin.dsl.module

internal class Recreation(private val processDeath: Boolean) {
    var registry: SaveableStateRegistry? = null
    var saved: Map<String, List<Any?>>? = null
    var generation by mutableStateOf(0)
    var shown by mutableStateOf(true)

    private var owner: ViewModelStoreOwner = newOwner()

    private fun newOwner() = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    fun ownerOfGeneration(): ViewModelStoreOwner {
        if (processDeath && generation > 0) owner = newOwner()
        return owner
    }

    val killsProcess get() = processDeath
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.awaitText(label: String) = waitUntil(timeoutMillis = 15_000) {
    onAllNodes(hasText(label)).fetchSemanticsNodes().isNotEmpty()
}

internal fun ComposeUiTest.mosaicContent(
    recreation: Recreation,
    graph: GraphModel,
    holder: NavigatorsHolder,
    config: MosaicNavigationConfig
) = setContent {
    if (recreation.shown) {
        val generation = recreation.generation
        val registry = remember(generation) {
            SaveableStateRegistry(recreation.saved) { true }.also { recreation.registry = it }
        }
        val owner = remember(generation) { recreation.ownerOfGeneration() }
        CompositionLocalProvider(
            LocalSaveableStateRegistry provides registry,
            LocalViewModelStoreOwner provides owner
        ) {
            MosaicApplication(
                applicationId = "test",
                baseUrl = "http://localhost",
                dependencyInjectionConfig = mosaicDependencyInjectionConfig(
                    additionalKoinModule = module {
                        single<MosaicRepository> { FakeMosaicRepository(graph) }
                        single { holder }
                    }
                ),
                navigationConfig = config,
                appSplash = { }
            )
        }
    }
}

internal fun ComposeUiTest.recreate(recreation: Recreation) {
    runOnIdle {
        recreation.saved = recreation.registry!!.performSave()
        recreation.shown = false
    }
    waitForIdle()
    if (recreation.killsProcess) stopKoin()
    runOnIdle {
        recreation.generation++
        recreation.shown = true
    }
}
