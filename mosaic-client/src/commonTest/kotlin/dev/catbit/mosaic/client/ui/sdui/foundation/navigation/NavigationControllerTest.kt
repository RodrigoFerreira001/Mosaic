package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.test.testCase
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
    fun `navigate pushes the destination with its arguments`() = testCase {
        val controller = given { controller("home") }

        whenever { controller.navigate("detail", mapOf("id" to 3)) }

        then {
            assertEquals(listOf("home", "detail"), controller.ids())
            assertEquals(mapOf<String, Any>("id" to 3), controller.backStack.last().navigationData.data)
        }
    }

    @Test
    fun `single top ignores a destination that is already on top`() = testCase {
        val controller = given { controller("home", "detail") }

        whenever { controller.navigate("detail") }

        then { assertEquals(listOf("home", "detail"), controller.ids()) }
    }

    @Test
    fun `without single top the same screen is pushed again as a distinct entry`() = testCase {
        val controller = given { controller("home") }

        given { controller.navigate("detail", mapOf("id" to 1), launchSingleTop = false) }

        val (first, second) = whenever {
            controller.navigate("detail", mapOf("id" to 1), launchSingleTop = false)
            controller.backStack.takeLast(2)
        }

        then {
            assertEquals(first.navigationData, second.navigationData)
            assertNotEquals(first.instanceId, second.instanceId)
        }
    }

    @Test
    fun `pop up to inclusive removes the target too`() = testCase {
        val controller = given { controller("home", "list", "detail") }

        whenever { controller.navigate("settings", poppingUpTo = poppingUpTo("list", inclusive = true)) }

        then { assertEquals(listOf("home", "settings"), controller.ids()) }
    }

    @Test
    fun `pop up to not inclusive keeps the target`() = testCase {
        val controller = given { controller("home", "list", "detail") }

        whenever { controller.navigate("settings", poppingUpTo = poppingUpTo("list", inclusive = false)) }

        then { assertEquals(listOf("home", "list", "settings"), controller.ids()) }
    }

    @Test
    fun `pop up to a target that is not on the stack still pushes`() = testCase {
        val controller = given { controller("home") }

        whenever { controller.navigate("settings", poppingUpTo = poppingUpTo("missing")) }

        then { assertEquals(listOf("home", "settings"), controller.ids()) }
    }

    @Test
    fun `single top also skips the pop up step`() = testCase {
        val controller = given { controller("home", "list", "detail") }

        whenever { controller.navigate("detail", poppingUpTo = poppingUpTo("home", inclusive = true)) }

        then { assertEquals(listOf("home", "list", "detail"), controller.ids()) }
    }

    @Test
    fun `navigate clearing stack leaves only the destination`() = testCase {
        val controller = given { controller("home", "list") }

        whenever { controller.navigateClearingStack("settings", mapOf("a" to "b")) }

        then { assertEquals(listOf("settings"), controller.ids()) }
    }

    @Test
    fun `navigate clearing stack with single top keeps the stack when already on top`() = testCase {
        val controller = given { controller("home", "list") }

        whenever { controller.navigateClearingStack("list") }

        then { assertEquals(listOf("home", "list"), controller.ids()) }
    }

    @Test
    fun `go back on an empty stack does nothing`() = testCase {
        val controller = given { controller() }

        whenever { controller.goBack() }

        then { assertEquals(emptyList(), controller.ids()) }
    }

    @Test
    fun `snapshot and reset keep screens arguments and identities`() = testCase {
        val source = given { controller("home") }

        given { source.navigate("detail", mapOf("id" to 9)) }

        val target = given { controller("other") }

        whenever { target.reset(source.snapshot()) }

        then { assertEquals(source.backStack.toList(), target.backStack.toList()) }
    }
}
