package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

import androidx.compose.runtime.Immutable
import dev.catbit.mosaic.client.ui.sdui.foundation.graph.ScreenNavKey
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Serializable picture of one back stack entry: the screen, the arguments it was opened with and
 * its identity. The unit every navigation feature that outlives a composition (restoration,
 * deep links, browser history) exchanges instead of a live [ScreenNavKey].
 *
 * @property screenId the screen id the entry shows.
 * @property arguments the navigation arguments; never contains null values.
 * @property instanceId identity of the entry, unique within its navigator.
 */
@Immutable
@Serializable
data class EntrySnapshot(
    @SerialName("screenId")
    val screenId: String,
    @SerialName("arguments")
    val arguments: Map<String, AnySerializable> = emptyMap(),
    @SerialName("instanceId")
    val instanceId: String
) {

    /** Rebuilds the live back stack key this snapshot describes, keeping its [instanceId]. */
    fun toKey() = ScreenNavKey(
        id = screenId,
        navigationData = ScreenNavKey.NavigationData.of(arguments),
        instanceId = instanceId
    )
}

/** Captures this key as an [EntrySnapshot]. */
fun ScreenNavKey.toSnapshot() = EntrySnapshot(
    screenId = id,
    arguments = navigationData.data.orEmpty(),
    instanceId = instanceId
)

/**
 * Serializable picture of the whole navigator tree at one moment: the root back stack plus the
 * back stack of every nested navigator, each keyed by its `navigatorId`.
 *
 * Nested stacks are stored beside the root one, not inside its entries, because a nested stack
 * changes without any root entry changing.
 *
 * @property root the root navigator's entries, bottom of the stack first.
 * @property nested the entries of every nested navigator, by `navigatorId`.
 */
@Immutable
@Serializable
data class NavigationSnapshot(
    @SerialName("root")
    val root: List<EntrySnapshot>,
    @SerialName("nested")
    val nested: Map<String, List<EntrySnapshot>> = emptyMap()
)
