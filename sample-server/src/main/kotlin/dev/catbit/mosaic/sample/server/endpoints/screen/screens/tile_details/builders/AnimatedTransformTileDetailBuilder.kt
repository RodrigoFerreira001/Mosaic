package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object AnimatedTransformTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "AnimatedTransform"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Animates alpha, rotation, scale and translation of its children between a from and a to set of values, and is controlled by the animation events.",
            code = "AnimatedTransform(\n    id = \"badge\",\n    from = animatedValues(scaleX = 1f, scaleY = 1f),\n    to = animatedValues(scaleX = 1.3f, scaleY = 1.3f),\n    iterations = infiniteIterations(),\n    direction = alternateDirection(),\n    autoPlay = true\n) { /* children */ }",
            related = listOf(tileRelation("AnimatedVisibility"), tileRelation("AnimatedContent")),
        )
    }
}
