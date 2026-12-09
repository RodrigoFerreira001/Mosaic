package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class NavigationControllerTest {

    private fun controller(vararg ids: String): NavigationController {
        val backStack = NavBackStack<ScreenNavKey>()
        ids.forEach { backStack.add(ScreenNavKey(it)) }
        return NavigationController(backStack)
    }

    private fun NavigationController.ids() = backStack.map { it.id }

    @Test
    fun `navigate pushes the destination with its arguments`() {
        val controller = controller("home")

        controller.navigate("detail", mapOf("id" to 3))

        assertEquals(listOf("home", "detail"), controller.ids())
        assertEquals(mapOf<String, Any>("id" to 3), controller.backStack.last().navigationData.data)
    }

    @Test
    fun `single top ignores a destination that is already on top`() {
        val controller = controller("home", "detail")

        controller.navigate("detail")

        assertEquals(listOf("home", "detail"), controller.ids())
    }

    @Test
    fun `without single top the same screen is pushed again as a distinct entry`() {
        val controller = controller("home")

        controller.navigate("detail", mapOf("id" to 1), launchSingleTop = false)
        controller.navigate("detail", mapOf("id" to 1), launchSingleTop = false)

        val (first, second) = controller.backStack.takeLast(2)
        assertEquals(first.navigationData, second.navigationData)
        assertNotEquals(first.instanceId, second.instanceId)
    }

    @Test
    fun `pop up to inclusive removes the target too`() {
        val controller = controller("home", "list", "detail")

        controller.navigate("settings", poppingUpTo = poppingUpTo("list", inclusive = true))

        assertEquals(listOf("home", "settings"), controller.ids())
    }

    @Test
    fun `pop up to not inclusive keeps the target`() {
        val controller = controller("home", "list", "detail")

        controller.navigate("settings", poppingUpTo = poppingUpTo("list", inclusive = false))

        assertEquals(listOf("home", "list", "settings"), controller.ids())
    }

    @Test
    fun `pop up to a target that is not on the stack still pushes`() {
        val controller = controller("home")

        controller.navigate("settings", poppingUpTo = poppingUpTo("missing"))

        assertEquals(listOf("home", "settings"), controller.ids())
    }

    @Test
    fun `single top also skips the pop up step`() {
        val controller = controller("home", "list", "detail")

        controller.navigate("detail", poppingUpTo = poppingUpTo("home", inclusive = true))

        assertEquals(listOf("home", "list", "detail"), controller.ids())
    }

    @Test
    fun `navigate clearing stack leaves only the destination`() {
        val controller = controller("home", "list")

        controller.navigateClearingStack("settings", mapOf("a" to "b"))

        assertEquals(listOf("settings"), controller.ids())
    }

    @Test
    fun `navigate clearing stack with single top keeps the stack when already on top`() {
        val controller = controller("home", "list")

        controller.navigateClearingStack("list")

        assertEquals(listOf("home", "list"), controller.ids())
    }

    @Test
    fun `go back on an empty stack does nothing`() {
        val controller = controller()

        controller.goBack()

        assertEquals(emptyList(), controller.ids())
    }

    @Test
    fun `snapshot and reset keep screens arguments and identities`() {
        val source = controller("home")
        source.navigate("detail", mapOf("id" to 9))
        val target = controller("other")

        target.reset(source.snapshot())

        assertEquals(source.backStack.toList(), target.backStack.toList())
    }
}
