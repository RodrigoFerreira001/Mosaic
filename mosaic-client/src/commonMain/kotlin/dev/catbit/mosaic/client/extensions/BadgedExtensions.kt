package dev.catbit.mosaic.client.extensions

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

/**
 * Wraps this composable in a `BadgedBox` showing a badge, the rule shared by `TabItem.badgeText` and the
 * `badgeText` of the navigation bar and rail items: a `null` [badgeText] returns this unchanged, an empty one
 * shows the small dot badge and any other value shows its text. A `null` receiver stays `null`.
 */
fun (@Composable () -> Unit)?.badgedWith(
    badgeText: String?
): (@Composable () -> Unit)? {
    val content = this ?: return null
    if (badgeText == null) return content

    return {
        BadgedBox(
            badge = {
                if (badgeText.isEmpty()) Badge()
                else Badge { Text(badgeText) }
            },
            content = { content() }
        )
    }
}
