package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.browser

import kotlinx.coroutines.flow.Flow

/**
 * The slice of the browser's history the navigation binding needs. The web target implements it
 * on `window.history`; tests implement it with a fake that follows the same rules. A fragment is
 * the text after `#`, without the `#`. Each history entry carries an opaque state marker, which
 * the binding uses to recognise its own entries and to tell a typed address from one of them.
 */
internal interface BrowserApi {

    /** Fragment of the current entry. */
    val fragment: String

    /** State marker of the current entry, or `null` for an entry the binding did not write. */
    val state: String?

    /** Adds an entry after the current one (dropping the entries that were forward of it) and moves to it. */
    fun push(fragment: String, state: String)

    /** Rewrites the current entry. */
    fun replace(fragment: String, state: String)

    /** Moves through history by [delta] entries; the browser leaves the page when this walks off its start. */
    fun go(delta: Int)

    /** Emits whenever the current entry changed for a reason other than the binding's own calls: back, forward, or an edited address. */
    val changes: Flow<Unit>
}
