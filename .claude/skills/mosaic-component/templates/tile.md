### Tile — 5 arquivos + 2 registros

#### Estrutura de pacotes

```
mosaic-core/.../schemas/tile/tiles/[package]/[Name]TileSchema.kt
mosaic-server/.../builder/tile/builders/[package]/[Name]TileSchemaBuilder.kt
mosaic-client/.../implementations/tile/tiles/[package]/[name]/
    [Name]TileDefinition.kt
    [Name]TileHolder.kt
    [Name]TileHolderBuilder.kt
    [Name]TileRenderer.kt
```

Todo `TileSchema` tem os campos base `id`, `events`, `style`, `searchableTerms`, `visibility` — o Builder e a DSL sempre os expõem.

#### `[Name]TileSchemaBuilder.kt` — mosaic-server

`TileSchemaBuilder` é uma **classe abstrata** (herdar com parênteses).

```kotlin
package dev.catbit.mosaic.server.builder.tile.builders.[package]

import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema
import dev.catbit.mosaic.core.extensions.randomId
import kotlinx.collections.immutable.toImmutableList
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope
import dev.catbit.mosaic.server.builder.style.StyleSchemaBuilderScope
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilder
import dev.catbit.mosaic.server.builder.tile.TileSchemaBuilderScope

internal class [Name]TileSchemaBuilder(
    private val id: String,
    private val events: EventSchemaBuilderScope.() -> Unit,
    private val style: StyleSchemaBuilderScope.() -> Unit,
    private val searchableTerms: List<String>?,
    private val visibility: TileSchema.Visibility,
    // ↑ adicione os campos específicos do schema
) : TileSchemaBuilder<[Name]TileSchema>() {

    override fun build() = [Name]TileSchema(
        id = id,
        events = EventSchemaBuilderScope().apply(events).build(),
        style = StyleSchemaBuilderScope().apply(style).buildStyle(),
        searchableTerms = searchableTerms?.toImmutableList(),
        visibility = visibility,
        // ↑ mapeie os campos
    )
}

fun TileSchemaBuilderScope.[Name](
    id: String = randomId(),
    events: EventSchemaBuilderScope.() -> Unit = {},
    style: StyleSchemaBuilderScope.() -> Unit = {},
    searchableTerms: List<String>? = null,
    visibility: TileSchema.Visibility = TileSchema.Visibility.VISIBLE,
    // ↑ parâmetros específicos
) {
    addBuilder(
        [Name]TileSchemaBuilder(
            id = id,
            events = events,
            style = style,
            searchableTerms = searchableTerms,
            visibility = visibility,
            // ↑ passe os parâmetros
        )
    )
}
```

> **Tile container (com `tiles: List<TileSchema>`):** adicionar `private val tiles: TileSchemaBuilderScope.() -> Unit` no builder, mapear com `tiles = TileSchemaBuilderScope().apply(tiles).build()`, e na DSL colocar `tiles: TileSchemaBuilderScope.() -> Unit` como **último** parâmetro (trailing lambda, sem default) — ver `ColumnTileSchemaBuilder`.
>
> **Helpers utilitários de valores do schema** (estilo `AligmentHelper`): quando o schema tiver sealed types próprios, criar funções `fun xxxYyy() = Schema.Subtipo.Valor` no próprio arquivo do builder — ver `AdaptiveVisibilityTileSchemaBuilder`.

#### `[Name]TileDefinition.kt` — mosaic-client

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.TileDefinition
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema

object [Name]TileDefinition : TileDefinition<[Name]TileSchema> {
    override val tileSchemaClass = [Name]TileSchema::class
    override val tileRenderer = [Name]TileRenderer
    override val tileHolderBuilder = [Name]TileHolderBuilder
}
```

#### `[Name]TileHolder.kt` — mosaic-client

Listas do holder são `MutableList`. Tile folha:

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema
import dev.catbit.mosaic.core.extensions.immutableMapTo

class [Name]TileHolder(
    override val id: String,
    override var tile: [Name]TileSchema,
    override val events: MutableList<EventHolder<*>>,
    override val tiles: MutableList<TileHolder<*>>? = null
) : TileHolder<[Name]TileSchema>() {

    override fun getTileSchema() = tile.copy(
        events = events.immutableMapTo { it.get() }
    )
}
```

> **Tile container:** `override val tiles: MutableList<TileHolder<*>>` (não-nulo, sem default) e `getTileSchema()` também copia os filhos:
> ```kotlin
> override fun getTileSchema() = tile.copy(
>     tiles = tiles.immutableMapTo { it.get() },
>     events = events.immutableMapTo { it.get() }
> )
> ```

#### `[Name]TileHolderBuilder.kt` — mosaic-client

O parâmetro chama-se `tileModel` e o `BuilderScope` oferece `buildEventHolders()` / `buildTileHolders()`.

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolderBuilder
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema

object [Name]TileHolderBuilder : TileHolderBuilder<[Name]TileSchema, [Name]TileHolder> {

    override fun BuilderScope.build(
        tileModel: [Name]TileSchema
    ) = with(tileModel) {
        [Name]TileHolder(
            id = id,
            tile = tileModel,
            events = events.buildEventHolders(),
            // container: tiles = tiles.buildTileHolders()
        )
    }
}
```

#### `[Name]TileRenderer.kt` — mosaic-client

`TileRenderer` tem **um único type param** (o schema) e o `Render` é extensão de `TileRenderingScope` recebendo o schema:

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.[package].[name]

import androidx.compose.runtime.Composable
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderer
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.renderer.TileRenderingScope
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema

object [Name]TileRenderer : TileRenderer<[Name]TileSchema> {

    @Composable
    override fun TileRenderingScope.Render(
        tileSchema: [Name]TileSchema
    ) {
        TODO("[Name]TileRenderer not yet implemented")
    }
}
```

> Esqueleto típico de implementação real (ver `ColumnTileRenderer`):
> ```kotlin
> with(tileSchema) {
>     val modifier = Modifier
>         .visible(isVisible())                      // androidx.compose.foundation.layout.visible
>         .testTag(tileSchema.id)                    // androidx.compose.ui.platform.testTag — Regra 12
>         .styledWith(style = style, onClick = onClick(events))
>
>     /* composable raiz */ {
>         RenderChildren(tiles)                      // containers
>     }
> }
> ```

#### Registro 1 — `MosaicSerializer.kt` (mosaic-core)

Arquivo: `mosaic-core/.../serialization/MosaicSerializer.kt`

```kotlin
// 1. Adicionar import
import dev.catbit.mosaic.core.data.schemas.tile.tiles.[package].[Name]TileSchema

// 2. Adicionar na propriedade defaultTileSerializers do companion object
companion object {
    val defaultTileSerializers: Map<KClass<out TileSchema>, KSerializer<out TileSchema>>
        get() = mapOf(
            // ...
            [Name]TileSchema::class to [Name]TileSchema.serializer(),
            // ...
        )
}
```

#### Registro 2 — `MosaicModules.kt` (mosaic-client)

```kotlin
// 1. Adicionar import
import dev.catbit.mosaic.client.ui.sdui.implementations.tile.tiles.[package].[name].[Name]TileDefinition

// 2. Adicionar na lista baseTilesDefinitions
private val baseTilesDefinitions = listOf(
    // ...
    [Name]TileDefinition,
)
```
