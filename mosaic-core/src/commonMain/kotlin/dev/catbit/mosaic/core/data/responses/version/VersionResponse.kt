package dev.catbit.mosaic.core.data.responses.version

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * The wire shape of a cache-version check — the backend's current content version, compared against
 * the client's own locally cached version (`CheckCacheVersionUseCase`) to decide whether cached
 * screens/graph should be invalidated. Consumed only at the repository layer.
 *
 * @property version the backend's current content version. The client invalidates its cached
 * screens and initial graph only when this is greater than the version it stored last, or when it has
 * none stored, so the number must only ever go up for a given install. The request carries the
 * `x-mosaic-app-version` header when the app supplied an `appVersion`, so the answer can depend on the
 * app release.
 */
@Serializable
data class VersionResponse(
    @SerialName("version")
    val version: Long
)
