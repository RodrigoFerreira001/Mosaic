package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.screen.get_screen

/**
 * Picks the navigation arguments a screen request carries as query parameters: only strings,
 * booleans and numbers (lists and maps are skipped), optionally narrowed to [keys], or none at all
 * when [send] is `false`.
 *
 * @param send whether any argument is sent.
 * @param keys when non-null, the only argument keys that may be sent.
 * @return the parameters to send, never `null`.
 */
internal fun Map<String, Any>.toNavigationQueryParameters(
    send: Boolean,
    keys: List<String>?
): Map<String, Any> =
    if (!send) {
        emptyMap()
    } else {
        filter { (key, value) ->
            (keys == null || key in keys) && (value is String || value is Boolean || value is Number)
        }
    }
