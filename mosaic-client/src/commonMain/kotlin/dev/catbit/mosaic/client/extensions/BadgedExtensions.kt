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

/**
 * Wraps this composable in a `BadgedBox` whose badge is the [badge] slot, the way a host tile (`Icon`,
 * `IconButton`) carries a `badge` tile: the badge overlaps the top end of this composable without enlarging
 * it. A `null` [badge] returns this unchanged.
 */
fun (@Composable () -> Unit).badgedWithTile(
    badge: (@Composable () -> Unit)?
): @Composable () -> Unit {
    if (badge == null) return this
    val content = this

    return {
        BadgedBox(
            badge = { badge() },
            content = { content() }
        )
    }
}
