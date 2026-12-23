package dev.catbit.mosaic.client.test.support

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
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import dev.catbit.mosaic.client.application.MosaicApplication
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.client.application.mosaicDependencyInjectionConfig
import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import org.koin.core.context.stopKoin
import org.koin.dsl.module

/**
 * State that [mosaicContent] and [recreate] share to rebuild a running [MosaicApplication] in a
 * compose ui-test, as an Android configuration change does, or as a process death does when
 * [processDeath] is `true`.
 *
 * On each [recreate] the saveable state is saved from [registry] into [saved] and handed to the next
 * composition. With [processDeath] the ViewModels are dropped too (a new [ViewModelStoreOwner]) and
 * Koin is stopped, so only the saved state survives; without it the ViewModels are kept.
 */
class Recreation(private val processDeath: Boolean) {
    /** The registry of the current composition; saved by [recreate]. */
    var registry: SaveableStateRegistry? = null
    /** The state saved by the last [recreate], restored by the next composition. */
    var saved: Map<String, List<Any?>>? = null

    /** How many times the content was recreated; a new value builds a new composition. */
    var generation by mutableStateOf(0)

    /** Whether the content is in the composition; [recreate] removes it, then puts it back. */
    var shown by mutableStateOf(true)

    private var owner: ViewModelStoreOwner = newOwner()

    private fun newOwner() = object : ViewModelStoreOwner {
        override val viewModelStore = ViewModelStore()
    }

    /** The ViewModel owner of the current generation: a new one after a process death, else the same. */
    fun ownerOfGeneration(): ViewModelStoreOwner {
        if (processDeath && generation > 0) owner = newOwner()
        return owner
    }

    /** Whether [recreate] simulates a process death. */
    val killsProcess get() = processDeath
}

/** Waits, up to 15 real seconds, until some node shows [label]. */
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.awaitText(label: String) = waitUntil(timeoutMillis = 15_000) {
    onAllNodes(hasText(label)).fetchSemanticsNodes().isNotEmpty()
}

/**
 * Sets a [MosaicApplication] as the test's content, served by a [FakeMosaicRepository] over [graph],
 * with [holder] as its navigators and [config] as its navigation config, under the saveable state
 * and ViewModel owner of [recreation].
 */
fun ComposeUiTest.mosaicContent(
    recreation: Recreation,
    graph: GraphModel,
    holder: NavigatorsHolder,
    config: MosaicNavigationConfig,
    backGesture: BackGesture = BackGesture()
) = setContent {
    if (recreation.shown) {
        val generation = recreation.generation
        val registry = remember(generation) {
            SaveableStateRegistry(recreation.saved) { true }.also { recreation.registry = it }
        }
        val owner = remember(generation) { recreation.ownerOfGeneration() }
        CompositionLocalProvider(
            LocalSaveableStateRegistry provides registry,
            LocalNavigationEventDispatcherOwner provides backGesture,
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

/**
 * Saves the content's state, removes it from the composition, stops Koin when [Recreation.killsProcess],
 * and composes it again with the saved state.
 */
fun ComposeUiTest.recreate(recreation: Recreation) {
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
