package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.chips.input_chip

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilderManager
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.image.icon.IconTileHolderBuilder
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.wrapStyle
import dev.catbit.mosaic.core.data.schemas.icon.IconSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.chips.InputChipTileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.image.IconTileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import org.koin.dsl.koinApplication
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class InputChipTileHolderTest {

    private val builderScope = BuilderScope(
        tileHolderBuilderManager = TileHolderBuilderManager(
            mapOf(
                InputChipTileSchema::class to InputChipTileHolderBuilder,
                IconTileSchema::class to IconTileHolderBuilder
            )
        ),
        eventHolderBuilderManager = EventHolderBuilderManager(emptyMap()),
        serializer = MosaicSerializer(),
        koinScope = koinApplication { }.koin.createScope<Any>("input-chip-holder-test")
    )

    private fun avatar(text: String = "person") = IconTileSchema(
        id = "avatar", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, icon = IconSchema(name = text)
    )

    private fun chip(avatar: TileSchema?) = InputChipTileSchema(
        id = "chip", events = null, style = wrapStyle, searchableTerms = null,
        visibility = TileSchema.Visibility.VISIBLE, text = "Chip", selected = false, enabled = true,
        avatar = avatar
    )

    private fun holderOf(tile: InputChipTileSchema) =
        with(builderScope) { with(InputChipTileHolderBuilder) { build(tile) } }

    @Test
    fun theSchemaReadBackFromTheHolderKeepsTheAvatar() {
        val holder = holderOf(chip(avatar()))

        val schema = holder.get()

        assertEquals("avatar", schema.avatar?.id)
        assertEquals(IconSchema(name = "person"), (schema.avatar as IconTileSchema).icon)
    }

    @Test
    fun theAvatarIsAChildHolderSoItCanBeFoundById() {
        val holder = holderOf(chip(avatar()))

        assertEquals("avatar", holder.getTileHolder("avatar")?.id)
        assertEquals(1, holder.getChildrenCount())
    }

    @Test
    fun aChipWithoutAvatarHasNoChildren() {
        val holder = holderOf(chip(null))

        assertNull(holder.getTileHolder("avatar"))
        assertNull(holder.getChildrenCount())
        assertNull(holder.get().avatar)
    }

    @Test
    fun theSelectedStateStillProducesItsValue() {
        val holder = holderOf(chip(avatar()))

        assertEquals(mapOf("k" to false), holder.produceValueWithKey("k"))
    }
}
