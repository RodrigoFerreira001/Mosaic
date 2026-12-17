package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object AnimatedContentTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "AnimatedContent"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Swaps one piece of content for another by key, with a transition between them.",
            code = "AnimatedContent(id = \"area\", currentKey = \"loading\", transition = fadeThrough()) {\n    content(\"loading\") { /* spinner */ }\n    content(\"done\") { /* result */ }\n}",
            related = listOf(tileRelation("AnimatedVisibility"), tileRelation("AnimatedTransform")),
        )
    }
}
