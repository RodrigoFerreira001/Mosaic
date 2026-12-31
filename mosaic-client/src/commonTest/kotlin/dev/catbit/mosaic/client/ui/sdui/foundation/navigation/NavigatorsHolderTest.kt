package dev.catbit.mosaic.client.ui.sdui.foundation.navigation

import androidx.navigation3.runtime.NavBackStack
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.EntrySnapshot
import dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration.NavigationSnapshot
import dev.catbit.mosaic.test.testCase
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertSame
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NavigatorsHolderTest {

    private fun controller(vararg ids: String): NavigationController {
        val backStack = NavBackStack<ScreenNavKey>()
        ids.forEach { backStack.add(ScreenNavKey(it)) }
        return NavigationController(backStack)
    }

    private fun entry(screenId: String, instanceId: String = screenId) =
        EntrySnapshot(screenId, emptyMap(), instanceId)

    private fun NavigationController.ids() = backStack.map { it.id }

    @Test
    fun `snapshot captures the root and every nested navigator`() = testCase {
        val holder = given { NavigatorsHolder() }

        given {
            holder.registerNavigator("root", controller("home"))
            holder.registerNavigator("tabs", controller("about", "events"))
        }

        val snapshot = whenever { holder.snapshot() }

        then {
            assertEquals(listOf("home"), snapshot.root.map { it.screenId })
            assertEquals(listOf("about", "events"), snapshot.nested.getValue("tabs").map { it.screenId })
        }
    }

    @Test
    fun `apply resets the root and a nested navigator that is registered`() = testCase {
        val holder = given { NavigatorsHolder() }
        val root = given { controller("home") }
        val tabs = given { controller("about") }

        given {
            holder.registerNavigator("root", root)
            holder.registerNavigator("tabs", tabs)
        }

        whenever { holder.apply(NavigationSnapshot(root = listOf(entry("a"), entry("b")), nested = mapOf("tabs" to listOf(entry("events"))))) }

        then {
            assertEquals(listOf("a", "b"), root.ids())
            assertEquals(listOf("events"), tabs.ids())
        }
    }

    @Test
    fun `a nested step for a navigator that does not exist yet is held until it asks`() = testCase {
        val holder = given { NavigatorsHolder() }

        given { holder.registerNavigator("root", controller("home")) }

        whenever { holder.apply(NavigationSnapshot(root = listOf(entry("home")), nested = mapOf("tabs" to listOf(entry("events"))))) }

        then {
            assertEquals(listOf("events"), holder.consumePending("tabs")?.map { it.screenId })
            assertNull(holder.consumePending("tabs"))
        }
    }

    @Test
    fun `entries held for a navigator are dropped when the host leaves`() = testCase {
        val holder = given { NavigatorsHolder() }

        given {
            holder.registerNavigator("root", controller("home"))
            holder.apply(NavigationSnapshot(root = listOf(entry("home")), nested = mapOf("tabs" to listOf(entry("events")))))
        }

        whenever { holder.clearPending() }

        then { assertNull(holder.consumePending("tabs")) }
    }

    @Test
    fun `applying a new snapshot discards entries held by an older one`() = testCase {
        val holder = given { NavigatorsHolder() }

        given {
            holder.registerNavigator("root", controller("home"))
            holder.apply(NavigationSnapshot(root = listOf(entry("home")), nested = mapOf("tabs" to listOf(entry("events")))))
        }

        whenever { holder.apply(NavigationSnapshot(root = listOf(entry("other")))) }

        then { assertNull(holder.consumePending("tabs")) }
    }

    @Test
    fun `an unregistered navigator is no longer reset`() = testCase {
        val holder = given { NavigatorsHolder() }
        val tabs = given { controller("about") }

        given {
            holder.registerNavigator("root", controller("home"))
            holder.registerNavigator("tabs", tabs)
            holder.unregisterNavigator("tabs")
        }

        whenever { holder.apply(NavigationSnapshot(root = listOf(entry("home")), nested = mapOf("tabs" to listOf(entry("events"))))) }

        then { assertEquals(listOf("about"), tabs.ids()) }
    }

    @Test
    fun `a replaced host does not unregister its successor`() = testCase {
        val holder = given { NavigatorsHolder() }
        val old = given { controller("about") }
        val new = given { controller("about") }

        whenever {
            holder.registerNavigator("tabs", old)
            holder.registerNavigator("tabs", new)
        }

        then {
            assertFalse(holder.unregisterNavigator("tabs", old))
            assertSame(new, holder["tabs"])
            assertTrue(holder.unregisterNavigator("tabs", new))
            assertNull(holder["tabs"])
        }
    }

    @Test
    fun `recreated hosts get every nested stack parked instead of resetting the old navigator`() = testCase {
        val holder = given { NavigatorsHolder() }
        val old = given { controller("about") }

        given {
            holder.registerNavigator("root", controller("home"))
            holder.registerNavigator("tabs", old)
        }

        whenever {
            holder.apply(
                NavigationSnapshot(root = listOf(entry("home")), nested = mapOf("tabs" to listOf(entry("events")))),
                hostsRecreated = true
            )
        }

        then {
            assertEquals(listOf("about"), old.ids())
            assertEquals(listOf("events"), holder.consumePending("tabs")?.map { it.screenId })
        }
    }

    @Test
    fun `a location with the live root entries resets the nested navigator at once`() = testCase {
        val holder = given { NavigatorsHolder() }
        val tabs = given { controller("about") }

        given {
            holder.registerNavigator("root", controller("home", "host"))
            holder.registerNavigator("tabs", tabs)
        }

        val liveRoot = given { holder.snapshot().root }

        whenever { holder.applyLocation(NavigationSnapshot(root = liveRoot, nested = mapOf("tabs" to listOf(entry("events"))))) }

        then {
            assertEquals(listOf("events"), tabs.ids())
            assertNull(holder.consumePending("tabs"))
        }
    }

    @Test
    fun `a location with new root entries parks the nested ones for the new hosts`() = testCase {
        val holder = given { NavigatorsHolder() }
        val tabs = given { controller("about") }

        given {
            holder.registerNavigator("root", controller("home", "host"))
            holder.registerNavigator("tabs", tabs)
        }

        whenever {
            holder.applyLocation(
                NavigationSnapshot(
                    root = listOf(entry("home", "new-home"), entry("host", "new-host")),
                    nested = mapOf("tabs" to listOf(entry("events")))
                )
            )
        }

        then {
            assertEquals(listOf("about"), tabs.ids())
            assertEquals(listOf("events"), holder.consumePending("tabs")?.map { it.screenId })
        }
    }

    @Test
    fun `the top screen and the stack from the top are read from the root unless a navigator is named`() = testCase {
        val holder = given { NavigatorsHolder() }

        whenever {
            holder.registerNavigator(NavigatorsHolder.ROOT_NAVIGATOR_ID, controller("home", "details"))
            holder.registerNavigator("tabs", controller("about", "events"))
        }

        then {
            assertEquals("details", holder.topScreenId())
            assertEquals(listOf("details", "home"), holder.screenIdsFromTop())
            assertEquals("events", holder.topScreenId("tabs"))
            assertEquals(listOf("events", "about"), holder.screenIdsFromTop("tabs"))
            assertNull(holder.topScreenId("missing"))
            assertEquals(emptyList(), holder.screenIdsFromTop("missing"))
        }
    }

    @Test
    fun `going back pops the innermost navigator that can still go back and then the root`() = testCase {
        val holder = given { NavigatorsHolder() }
        val root = given { controller("home", "details") }
        val tabs = given { controller("about", "events") }
        val drawer = given { controller("menu") }

        whenever {
            holder.registerNavigator(NavigatorsHolder.ROOT_NAVIGATOR_ID, root)
            holder.registerNavigator("tabs", tabs)
            holder.registerNavigator("drawer", drawer)
        }

        then {
            assertTrue(holder.goBackInnermost())
            assertEquals(listOf("about"), tabs.ids())
            assertEquals(listOf("home", "details"), root.ids())
            assertTrue(holder.goBackInnermost())
            assertEquals(listOf("home"), root.ids())
            assertFalse(holder.goBackInnermost())
            assertEquals(listOf("home"), root.ids())
            assertEquals(listOf("about"), tabs.ids())
            assertEquals(listOf("menu"), drawer.ids())
        }
    }

    @Test
    fun `going back with no navigator registered does nothing`() = testCase {
        val wentBack = whenever { NavigatorsHolder().goBackInnermost() }

        then { assertFalse(wentBack) }
    }
}
