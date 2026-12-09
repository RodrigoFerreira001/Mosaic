package dev.catbit.mosaic.client.ui.sdui.foundation.screen

import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame

class ScreenExtrasHolderTest {

    private fun ScreenExtrasHolder.Scope.register(screenId: String) = registerExtra(
        screenId = screenId,
        initialTiles = persistentListOf(),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf()
    )

    @Test
    fun `a nested entry with the same screen id keeps its own extras`() {
        val holder = ScreenExtrasHolder()
        holder.forNavigator("root").register("about")
        holder.forNavigator("tabs").register("about")

        assertNotNull(holder.forNavigator("root").getExtraOrNull("about"))
        assertNotNull(holder.forNavigator("tabs").getExtraOrNull("about"))
    }

    @Test
    fun `removing a nested entry does not remove the root entry with the same id`() {
        val holder = ScreenExtrasHolder()
        holder.forNavigator("root").register("about")
        val rootExtra = holder.forNavigator("root").getExtra("about")
        holder.forNavigator("tabs").register("about")

        holder.forNavigator("tabs").removeExtra("about")

        assertSame(rootExtra, holder.forNavigator("root").getExtraOrNull("about"))
        assertNull(holder.forNavigator("tabs").getExtraOrNull("about"))
    }
}
