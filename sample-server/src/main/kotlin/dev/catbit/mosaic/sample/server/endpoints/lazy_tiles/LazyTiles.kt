package dev.catbit.mosaic.sample.server.endpoints.lazy_tiles

import dev.catbit.mosaic.server.builder.color.color
import dev.catbit.mosaic.server.builder.color.themeColorOnSurfaceVariant
import dev.catbit.mosaic.server.builder.icon.icon
import dev.catbit.mosaic.server.builder.placement.alignVerticallyToCenter
import dev.catbit.mosaic.server.builder.placement.arrangeHorizontallySpacedBy
import dev.catbit.mosaic.server.builder.placement.arrangeVerticallySpacedBy
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope
import dev.catbit.mosaic.server.builder.color.themeColorSurfaceContainerHighest
import dev.catbit.mosaic.server.builder.style.colorPainter
import dev.catbit.mosaic.server.builder.style.roundedCornerShape
import dev.catbit.mosaic.server.builder.tile.builders.image.AsyncImage
import dev.catbit.mosaic.server.builder.tile.builders.image.cropContentScale
import dev.catbit.mosaic.server.builder.tile.builders.image.urlImageModel
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Column
import dev.catbit.mosaic.server.builder.tile.builders.grouping.Row
import dev.catbit.mosaic.server.builder.tile.builders.image.Icon
import dev.catbit.mosaic.server.builder.tile.builders.text.SimpleText
import dev.catbit.mosaic.server.builder.typography.typographyBodySmall
import dev.catbit.mosaic.server.builder.typography.typographyTitleSmall
import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.coroutines.delay
import java.util.concurrent.atomic.AtomicInteger

/**
 * Backs the LazyTiles showroom demo: a real endpoint returning a JSON array of tile schemas, the
 * exact shape a `LazyTiles` tile's `url` is expected to resolve to. A short artificial delay
 * keeps the demo's placeholder shimmer actually visible; `?fail=true` returns a server error so
 * the demo's failureTiles branch can be exercised too. `lazy-tiles/counter` returns one text tile
 * that carries the number of requests served since the server started, so a reload is visible.
 */
private val counterRequests = AtomicInteger()

fun Route.lazyTiles() {
    get("lazy-tiles/counter") {
        delay(700)

        if (call.request.queryParameters["fail"] == "true") {
            call.respond(HttpStatusCode.InternalServerError)
            return@get
        }

        val attempt = counterRequests.incrementAndGet()
        val tiles = TileSchemaBuilderScope().apply {
            SimpleText(text = "Loaded by request number $attempt", typography = typographyTitleSmall())
        }.build()

        call.respond(tiles)
    }

    get("lazy-tiles/recommendations") {
        delay(900)

        if (call.request.queryParameters["fail"] == "true") {
            call.respond(HttpStatusCode.InternalServerError)
            return@get
        }

        val recommendations = listOf(
            Triple(16, "Mountain trail", "12 km, moderate"),
            Triple(17, "Coastal walk", "6 km, easy"),
            Triple(18, "Forest loop", "18 km, hard"),
            Triple(19, "River path", "9 km, easy")
        )

        val tiles = TileSchemaBuilderScope().apply {
            recommendations.forEach { (photoId, title, subtitle) ->
                Row(
                    style = { size(width = fillHorizontally(), height = wrapVertically()); padding(vertical = 6) },
                    arrangement = arrangeHorizontallySpacedBy(16),
                    alignment = alignVerticallyToCenter()
                ) {
                    AsyncImage(
                        model = urlImageModel("https://picsum.photos/id/$photoId/160/160"),
                        contentDescription = title,
                        contentScale = cropContentScale(),
                        placeholder = colorPainter(color(themeColorSurfaceContainerHighest())),
                        error = colorPainter(color(themeColorSurfaceContainerHighest())),
                        style = {
                            size(width = fixedHorizontally(72), height = fixedVertically(72))
                            clip(roundedCornerShape(all = 16))
                        }
                    )
                    Column(arrangement = arrangeVerticallySpacedBy(2), style = { size(width = weightHorizontally(1f), height = wrapVertically()) }) {
                        SimpleText(text = title, typography = typographyTitleSmall())
                        SimpleText(text = subtitle, typography = typographyBodySmall(), color = color(themeColorOnSurfaceVariant()))
                    }
                    Icon(icon = icon("chevron_right"))
                }
            }
        }.build()

        call.respond(tiles)
    }
}
