package dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.builders

import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomDetail
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.ShowroomKind
import dev.catbit.mosaic.sample.server.dsl.tiles.showroom.tileRelation
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.tile_details.TileDetailBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

object AnimatedVisibilityTileDetailBuilder : TileDetailBuilder {

    override fun canBuild(tileName: String) = tileName == "AnimatedVisibility"

    override fun TileSchemaBuilderScope.buildDetail(tileName: String) {
        ShowroomDetail(
            name = tileName,
            kind = ShowroomKind.TILE,
            overview = "Shows or hides its children with enter and exit transitions; the children leave composition after the exit.",
            code = "AnimatedVisibility(\n    id = \"panel\",\n    visible = false,\n    enter = listOf(EnterTransitionSchema.FadeIn(), EnterTransitionSchema.ScaleIn()),\n    exit = listOf(ExitTransitionSchema.FadeOut(), ExitTransitionSchema.ShrinkOut())\n) { /* children */ }",
            related = listOf(tileRelation("AnimatedTransform"), tileRelation("AnimatedContent")),
        )
    }
}
