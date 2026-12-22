package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.navigation

import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigationController
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.NavigatorsHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.screen.ScreenExtrasHolder
import kotlinx.collections.immutable.persistentListOf

/** Registers the navigator `nav`, whose graph declares a, b, c and d, with [stack] as its back stack. */
fun EventHarness.navigator(vararg stack: String): NavigationController {
    val extras = screen.koin.get<ScreenExtrasHolder>().forNavigator("nav")
    listOf("a", "b", "c", "d").forEach {
        extras.registerExtra(it, persistentListOf(), persistentListOf(), persistentListOf(), persistentListOf())
    }
    return NavigationController(NavBackStack<ScreenNavKey>().apply { stack.forEach { add(ScreenNavKey(it)) } }).also {
        screen.koin.get<NavigatorsHolder>().registerNavigator("nav", it)
    }
}

val NavigationController.ids get() = backStack.map { it.id }

val NavigationController.topData get() = backStack.last().navigationData.data
