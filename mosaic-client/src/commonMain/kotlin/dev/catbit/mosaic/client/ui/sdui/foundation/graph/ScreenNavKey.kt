package dev.catbit.mosaic.client.ui.sdui.foundation.graph

import androidx.compose.runtime.Immutable
import androidx.navigation3.runtime.NavKey
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.core.serialization.serializers.AnySerializable
import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One entry of a Mosaic back stack: which screen it shows, the arguments it was opened with, and
 * the identity of this particular entry.
 *
 * [instanceId] is what makes two pushes of the same screen with equal arguments two distinct
 * entries — each keeps its own state and popping one leaves the other intact. It is generated for
 * every push, serialized with the key, and kept across restoration, so per-entry state follows the
 * entry and not the screen id.
 *
 * @property id the screen id this entry shows.
 * @property navigationData the arguments the screen was opened with.
 * @property instanceId identity of this entry, unique within its navigator.
 */
@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class ScreenNavKey(
    @SerialName("id")
    val id: String,
    @SerialName("navigationData")
    val navigationData: NavigationData = NavigationData(null),
    @SerialName("instanceId")
    @EncodeDefault
    val instanceId: String = randomId()
) : NavKey {

    @Immutable
    @Serializable
    data class NavigationData(
        @SerialName("data")
        val data: Map<String, AnySerializable>? = null
    ) {
        companion object {
            /** Builds the data of an entry, treating "no arguments" the same whether [arguments] is
             * `null` or empty, so equal entries compare equal however they were created. */
            fun of(arguments: Map<String, AnySerializable>?) =
                NavigationData(arguments?.takeIf { it.isNotEmpty() })
        }
    }
}
