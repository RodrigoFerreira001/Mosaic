### Evento — 5 arquivos + 2 registros

#### Estrutura de pacotes

```
mosaic-core/.../schemas/event/events/[package]/[Name]EventSchema.kt         ← criar o schema aqui (ponto de partida)
mosaic-server/.../builder/event/builders/[package]/[Name]EventBuilder.kt    ← server DSL
mosaic-client/.../implementations/event/events/[package]/[name]/
    [Name]EventDefinition.kt
    [Name]EventHolder.kt
    [Name]EventHolderBuilder.kt
    [Name]EventRunner.kt
```

#### `[Name]EventBuilder.kt` — mosaic-server

`EventSchemaBuilder` é uma **classe abstrata** (herdar com parênteses). Ids usam `randomId()`.

```kotlin
package dev.catbit.mosaic.server.builder.event.builders.[package]

import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.randomId
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilder
import dev.catbit.mosaic.server.builder.event.EventSchemaBuilderScope

internal class [Name]EventBuilder(
    private val id: String,
    private val trigger: EventTrigger,
    private val events: EventSchemaBuilderScope.() -> Unit = {},
    // ↑ adicione aqui os campos específicos do schema
) : EventSchemaBuilder<[Name]EventSchema>() {

    override fun build() = [Name]EventSchema(
        id = id,
        trigger = trigger,
        events = EventSchemaBuilderScope().apply(events).build(),
        // ↑ mapeie os campos específicos
    )
}

fun EventSchemaBuilderScope.[Name](
    id: String = randomId(),
    trigger: EventTrigger,
    events: EventSchemaBuilderScope.() -> Unit = {},
    // ↑ adicione os parâmetros específicos
) {
    addBuilder(
        [Name]EventBuilder(
            id = id,
            trigger = trigger,
            events = events,
            // ↑ passe os parâmetros
        )
    )
}
```

#### `[Name]EventDefinition.kt` — mosaic-client

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.definitions.EventDefinition
import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema

object [Name]EventDefinition : EventDefinition<[Name]EventSchema> {
    override val eventSchemaClass = [Name]EventSchema::class
    override val eventRunner = [Name]EventRunner
    override val eventHolderBuilder = [Name]EventHolderBuilder
}
```

#### `[Name]EventHolder.kt` — mosaic-client

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolder
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.tile.TileHolder
import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema
import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import dev.catbit.mosaic.core.extensions.immutableMapTo

class [Name]EventHolder(
    override val id: String,
    override var event: [Name]EventSchema,
    override val trigger: EventTrigger,
    override val events: List<EventHolder<*>>?,
    override val tiles: List<TileHolder<*>>? = null
) : EventHolder<[Name]EventSchema>() {

    override fun getEventSchema() = event.copy(
        events = events?.immutableMapTo { it.get() }
    )
}
```

#### `[Name]EventHolderBuilder.kt` — mosaic-client

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.BuilderScope
import dev.catbit.mosaic.client.ui.sdui.foundation.tiles.holder.event.EventHolderBuilder
import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema

object [Name]EventHolderBuilder : EventHolderBuilder<[Name]EventSchema, [Name]EventHolder> {

    override fun BuilderScope.build(
        eventSchema: [Name]EventSchema
    ) = with(eventSchema) {
        [Name]EventHolder(
            id = id,
            event = eventSchema,
            trigger = trigger,
            events = events.buildEventHolders()
        )
    }
}
```

#### `[Name]EventRunner.kt` — mosaic-client

```kotlin
package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.[package].[name]

import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunner
import dev.catbit.mosaic.client.ui.sdui.foundation.events.EventRunningScope
import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema

object [Name]EventRunner : EventRunner<[Name]EventSchema> {
    override suspend fun EventRunningScope.runEvent(event: [Name]EventSchema) {
        TODO("[Name]EventRunner not yet implemented")
    }
}
```

> Padrão síncrono com tratamento de erro (ver `TriggerEventEventRunner`):
> ```kotlin
> override suspend fun EventRunningScope.runEvent(event: [Name]EventSchema) {
>     runSafely(
>         onError = {
>             onTrigger(EventTriggers.onFailure(), data = it)
>             logError(tag = "[Name]EventRunner", throwable = it)
>         }
>     ) {
>         /* lógica */
>         onTrigger(EventTriggers.onSuccess())
>     }
> }
> ```
> `runSafely` vem de `dev.catbit.mosaic.core.extensions.runSafely`.
>
> Padrão assíncrono/IO (eventos como GetData, EvaluateData) — `runEvent` já é `suspend`, basta envolver o corpo em `withContext(Dispatchers.IO)`, sem wrapper especial nenhum:
> ```kotlin
> override suspend fun EventRunningScope.runEvent(event: [Name]EventSchema) {
>     withContext(Dispatchers.IO) {
>         val result = runCatching { /* lógica */ }
>             .getOrElse {
>                 onTrigger(EventTriggers.onFailure(), data = it)
>                 return@withContext
>             }
>         onTrigger(EventTriggers.onSuccess(), data = result)
>     }
> }
> ```

#### Registro 1 — `MosaicSerializer.kt` (mosaic-core)

Arquivo: `mosaic-core/.../serialization/MosaicSerializer.kt`

```kotlin
// 1. Adicionar import
import dev.catbit.mosaic.core.data.schemas.event.events.[package].[Name]EventSchema

// 2. Adicionar na propriedade defaultEventSerializers do companion object (manter agrupado por categoria)
companion object {
    val defaultEventSerializers: Map<KClass<out EventSchema>, KSerializer<out EventSchema>>
        get() = mapOf(
            // ...
            [Name]EventSchema::class to [Name]EventSchema.serializer(),
            // ...
        )
}
```

> **Trigger novo?** Registrar também em `defaultEventTriggerSerializers` (mesmo `companion object`, ordem alfabética) **e** criar a factory function em `EventTriggers.kt` (`fun on[X]() = On[X]EventTrigger`).

#### Registro 2 — `MosaicModules.kt` (mosaic-client)

```kotlin
// 1. Adicionar import
import dev.catbit.mosaic.client.ui.sdui.implementations.event.events.[package].[name].[Name]EventDefinition

// 2. Adicionar na lista baseEventsDefinitions (manter agrupado por categoria)
private val baseEventsDefinitions = listOf(
    // ...
    [Name]EventDefinition,
)
```
