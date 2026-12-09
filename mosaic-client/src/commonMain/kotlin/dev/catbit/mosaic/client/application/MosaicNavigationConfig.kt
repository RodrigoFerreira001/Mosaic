package dev.catbit.mosaic.client.application

import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

/**
 * How the browser's history follows the app's navigation on the web target. Ignored on every other
 * platform.
 */
enum class BrowserNavigationMode {
    /** Every change of location, in any navigator, adds a history entry: Back and Forward move through the places the user has been, in order, including the tab a nested navigator showed then. */
    Chronological,

    /** History does not grow as the user navigates: Back pops the innermost navigator that can pop, like the system back gesture, and leaves the page only when nothing can pop; Forward has no effect. */
    Hierarchical,
}

/**
 * Everything a host app can tell `MosaicApplication` about navigation entry points.
 *
 * @property browserMode how browser history follows navigation on the web target: the URL fragment
 * always carries the current location (a declared deep link with its values filled in, or the
 * reserved `~/` form), a typed or shared fragment is a deep link, and a reload returns to the same
 * place. Fixed for the lifetime of the page. The sample web app takes it from the query string,
 * `?browserMode=chronological`.
 * @property initialDeepLink link the app was launched with — a URL or a path; scheme and host are
 * ignored. Consumed once, when the first navigation stack is built, and ignored when that stack
 * is restored. An app must pass it only on a fresh launch, not when its activity is recreated.
 * @property deepLinks links that arrive while the app runs, such as a new Android intent; each
 * replaces the whole navigation stack with the route of its deep link.
 */
@Immutable
data class MosaicNavigationConfig(
    val browserMode: BrowserNavigationMode = BrowserNavigationMode.Hierarchical,
    val initialDeepLink: String? = null,
    val deepLinks: Flow<String> = emptyFlow(),
)
