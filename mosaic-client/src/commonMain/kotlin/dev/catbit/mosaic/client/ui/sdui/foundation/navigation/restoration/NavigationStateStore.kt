package dev.catbit.mosaic.client.ui.sdui.foundation.navigation.restoration

/**
 * Where the navigator tree is kept between launches of the app, on platforms whose own saved state
 * does not outlive the page (the web: a reload starts a new composition from nothing). The text it
 * holds is an encoded `NavigationSnapshot`; the store never interprets it.
 *
 * Replace the default with a Koin binding of your own in `additionalKoinModule`.
 */
interface NavigationStateStore {

    /** @return the last text written, or `null` when nothing is stored or it cannot be read. */
    fun read(): String?

    /** Replaces the stored text with [encoded]. */
    fun write(encoded: String)

    /** Removes whatever is stored. */
    fun clear()
}

/**
 * Keeps the text in memory only — it lives as long as the process, which is what Android and
 * Desktop need because their own saved state already covers recreation and process death.
 */
class InMemoryNavigationStateStore : NavigationStateStore {

    private var stored: String? = null

    override fun read() = stored

    override fun write(encoded: String) {
        stored = encoded
    }

    override fun clear() {
        stored = null
    }
}
