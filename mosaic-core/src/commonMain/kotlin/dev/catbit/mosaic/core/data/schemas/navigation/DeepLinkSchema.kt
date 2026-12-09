package dev.catbit.mosaic.core.data.schemas.navigation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A URL a `Graph` entry can be opened from, and the route it resolves to. The backend declares it,
 * so the set of links changes without a client release. An entry without deep links is unreachable
 * by URL.
 *
 * A [pattern] is made of path segments and optional query keys. A literal segment matches an equal
 * segment; `{name}` captures a non-empty segment as the string argument `name`; `{name:type}`
 * captures it as a typed argument, `type` being `int`, `long`, `double` or `boolean`, and the
 * pattern does not match when the value does not parse as that type. Query keys of the pattern
 * match in any order and query keys of the link that the pattern does not name are ignored. When
 * several patterns match a link, the one with the most literal segments wins, then the one with the
 * most captured arguments, then the one declared first. Scheme and host of a link are ignored.
 *
 * @property pattern the URL pattern, for example `tiles/{event}` or `items/{id:int}?page={page}`.
 * @property route ordered steps the link opens: parents first, target last. Never empty.
 */
@Serializable
data class DeepLinkSchema(
    @SerialName("pattern") val pattern: String,
    @SerialName("route") val route: List<RouteStep>,
)

/**
 * One screen a deep link opens, on one navigator.
 *
 * The last step of a route receives every argument the pattern captured, under the placeholder
 * name. [arguments] adds to that on any step: each value is a literal, or `{name}` to take the
 * captured argument `name` (keeping its type); an explicit argument wins over a captured one with
 * the same name.
 *
 * @property screenId id of the screen to open.
 * @property navigatorId navigator the step belongs to; `root` for the application's own back stack.
 * A step for a nested navigator is held until that navigator is created by its host screen, then
 * becomes its initial stack.
 * @property arguments extra navigation arguments for this step.
 */
@Serializable
data class RouteStep(
    @SerialName("screenId") val screenId: String,
    @SerialName("navigatorId") val navigatorId: String = "root",
    @SerialName("arguments") val arguments: Map<String, String> = emptyMap(),
)
