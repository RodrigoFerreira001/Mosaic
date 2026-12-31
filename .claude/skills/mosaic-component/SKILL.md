---
name: mosaic-component
description: Use when creating, changing, renaming or removing a built-in Tile, Event or Trigger of the Mosaic framework itself (Schema, Builder, Definition, Holder, HolderBuilder, Renderer, Runner), in this repository. Has the file list, the registrations, the templates and the docs to sync. Not for custom tiles in an app that depends on Mosaic (skill mosaic-client).
---

# Criar ou alterar um Tile ou Event do Mosaic

Templates: [`templates/event.md`](templates/event.md), [`templates/tile.md`](templates/tile.md). API de `EventRunningScope`, `TileRenderingScope` e tipos de `AnySerializable`: [`templates/scopes.md`](templates/scopes.md). Substitua `[Name]`, `[name]` (snake_case) e `[package]`.

Antes, leia uma implementação real: `TriggerEventEvent*` para events, `ButtonTile*` e `ColumnTile*` para tiles. Se um template divergir delas, elas valem.

## Event novo

1. **`mosaic-core`** — Criar o `EventSchema` implementando a interface base. Adicionar `@Serializable`, `@SerialName`, `@Triggers([...])` (`@Triggers([])` se não dispara nada; `itemTriggers = [ItemTrigger(...)]` para um trigger que carrega o id de um item da lista do próprio schema) e um KDoc completo (descrição, campos, triggers disparados — ver padrão em qualquer `EventSchema` existente). Registrar em `MosaicSerializer`. Se o schema faltar em `@Triggers`, ou o trigger não estiver registrado, o `TriggerRegistryTest` de `mosaic-core` falha.
2. **`mosaic-server`** — Criar o `EventSchemaBuilder` e a função DSL de extensão correspondente (ver template).
3. **`mosaic-client`** — Em `ui/sdui/implementations/event/events/`, criar:
   - `[Name]EventDefinition` (object)
   - `[Name]EventRunner` (object, com placeholder `TODO()`)
   - `[Name]EventHolder` (class)
   - `[Name]EventHolderBuilder` (object)
4. Registrar o `EventDefinition` na lista `baseEventsDefinitions` em `MosaicModules.kt`.
5. Atualizar `skill/mosaic-server/references/events.md` com a nova entrada (Regra 8).
6. Atualizar a skill relevante (Regra 8).
7. Criar a página de detalhe em `sample-server/.../screens/event_details/builders/[Name]EventDetailBuilder.kt`, registrá-la no `eventDetailBuilderManager` e adicionar o card no catálogo em `EventsScreenBuilder.kt` (Regra 8).

## Tile novo

1. **`mosaic-core`** — Criar o `TileSchema` implementando a interface base. Adicionar `@Serializable`, `@SerialName`, `@Triggers([...])` (`@Triggers([])` se não dispara nada; `itemTriggers = [ItemTrigger(...)]` para um trigger que carrega o id de um item da lista do próprio schema) e um KDoc completo. Registrar em `MosaicSerializer`. Se o schema faltar em `@Triggers`, o `TriggerRegistryTest` de `mosaic-core` falha.
2. **`mosaic-server`** — Criar o `TileSchemaBuilder` e a função DSL de extensão correspondente (ver template).
3. **`mosaic-client`** — Em `ui/sdui/implementations/tile/tiles/`, criar:
   - `[Name]TileDefinition` (object)
   - `[Name]TileRenderer` (object, com placeholder `TODO()`; quando implementado, com `.testTag(tileSchema.id)` no modificador raiz e `itemTestTag` nos itens com id — Regra 12)
   - `[Name]TileHolder` (class)
   - `[Name]TileHolderBuilder` (object)
4. Registrar o `TileDefinition` na lista `baseTilesDefinitions` em `MosaicModules.kt`.
5. Atualizar `skill/mosaic-server/references/tiles.md` com a nova entrada (Regra 8).
6. Atualizar a skill relevante (Regra 8).
7. Criar a página de detalhe em `sample-server/.../screens/tile_details/builders/[Name]TileDetailBuilder.kt`, registrá-la no `tileDetailBuilderManager` e adicionar o card no catálogo em `TilesScreenBuilder.kt` (Regra 8).

Nos dois casos, escreva também a classe de teste, em `given`/`whenever`/`then` (`docs/testing.md`, "O formato" e "O que cada componente cobre").

## Cuidados

1. **Sempre ler o Schema antes de gerar.** O schema define os campos específicos que entram no Builder e no Holder.
2. **Sempre se basear nos templates** — nunca inventar estrutura nova.
3. **Sempre usar `EventSchemaBuilderScope()` / `TileSchemaBuilderScope()` sem argumentos dentro de `build()`** — nunca construir o scope diretamente. O invoke operator em `GenericBuilder` injeta os `compositionLocals` automaticamente.
4. **Cenários simples:** schema com campos primitivos/strings/AnySerializable → gerar direto com os templates.
5. **Cenários complexos → perguntar ao desenvolvedor antes de gerar.** Exemplos de complexidade:
   - Builder com escopo aninhado (ex: `GetData` tem `GetDataReadingBuilderScope` separado)
   - Holder que precisa guardar estado adicional além do schema
   - Schema com subtipos sealed (ex: `EvaluateDataEventSchema.Expression`)
   - Qualquer campo do schema que não seja primitivo, String, AnySerializable, List simples, EventSchema ou sealed simples já existente

   Nesses casos: apresentar a abordagem proposta e aguardar aprovação.

6. **Nunca usar `snapshotLocals()` dentro de um lambda lazy.** Se um builder precisa avaliar um sub-scope fora de `build()`, capturar o snapshot **antes** de `addBuilder()` — ver `BuildContext` em `docs/architecture.md` §4.
7. **Sempre atualizar catálogo, KDoc e skill após gerar boilerplate — ver Regra 8.** Nenhuma exceção, mesmo para um `TODO()` inicial: o placeholder também precisa aparecer documentado como pendente (ver "Implementação pendente" abaixo).

## Sincronizar (Regra 8)

Toda mudança em schema, builder, holder, renderer ou runner chega, na mesma tarefa, a:

1. **KDoc do schema**, a fonte primária, com `@Triggers`/`@ItemTrigger` iguais ao texto.
2. **Catálogo:** `skill/mosaic-server/references/tiles.md` ou `events.md`. É a única cópia. Entrada: descrição, tabela de parâmetros, snippet da DSL, triggers, notas. Mude junto `ShowroomCatalogDataTiles.kt` ou `ShowroomCatalogDataEvents.kt`, que alimenta as tabelas do showroom.
3. **Skills:** `skill/mosaic-client/` se muda o que um renderer ou runner customizado pode fazer; `skill/mosaic/` e `docs/architecture.md` se muda um mecanismo.
4. **Showroom:** a página de detalhe demonstra o comportamento atual (`docs/showroom.md`).
5. **Matriz de paridade** (só tiles): `docs/parity-matrix.md`, com os parâmetros lidos das fontes da versão do Material 3 em uso.

## Implementação pendente

Hoje nenhum renderer ou runner tem `TODO()`. Se um entrar assim, o catálogo o marca com `> **STATUS: TODO — implementação pendente. Aguarda instrução do desenvolvedor.**`, e ninguém infere a implementação.
