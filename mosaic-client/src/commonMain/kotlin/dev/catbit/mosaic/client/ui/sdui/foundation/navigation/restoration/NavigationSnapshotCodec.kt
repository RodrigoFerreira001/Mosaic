package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

import kotlinx.serialization.json.Json

/**
 * Encodes a [NavigationSnapshot] to a JSON string and back — the form a snapshot takes in browser
 * storage and history. Argument values keep their JSON-native types, so strings, booleans, numbers,
 * lists and maps come back with the same values; an integral number that fits 32 bits is decoded
 * as `Int`.
 */
object NavigationSnapshotCodec {

    private val json = Json {
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    /** Encodes [snapshot] as a JSON string. */
    fun encode(snapshot: NavigationSnapshot): String =
        json.encodeToString(NavigationSnapshot.serializer(), snapshot)

    /**
     * Decodes [text] into a [NavigationSnapshot].
     *
     * @return the snapshot, or a failure when [text] is not a valid snapshot — never throws.
     */
    fun decode(text: String): Result<NavigationSnapshot> = runCatching {
        json.decodeFromString(NavigationSnapshot.serializer(), text)
    }
}
