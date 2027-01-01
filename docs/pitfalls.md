# Armadilhas

O que já custou tempo e o código não conta. Uma linha entra aqui só quando a causa foi encontrada; defeito em aberto vai para o `ROADMAP.md`. Corrigiu a causa? Apague a linha.

## Rodar testes nesta máquina

- O Mac entra em repouso sozinho e congela uma suíte longa sem erro (2026-12-24: 51 min no iOS). Rode com `caffeinate -is`; em dúvida, `pmset -g log`.
- A suíte inteira do `mosaic-client` no Wasm já não cabe em poucos minutos (2026-12-24): os testes de tile levam de 1 a 2 s cada no browser, e os XMLs só aparecem no fim, então ela parece travada sem estar. O Karma derruba o browser após 90 s sem nenhum teste terminar; enquanto isso não acontece, ela avança. Rode por partes (`--tests '*.implementations.event.*'`, `'*.sdui.foundation.*'`, `'*.tile.tiles.<categoria>.*'`).
- `./gradlew ... -q | grep` que não imprime nada **não prova** que os testes passaram: confira os XMLs em `build/test-results/`.
- Uma chamada do Gradle por vez e uma plataforma por chamada: JVM, Android, iOS e Wasm juntos levaram o swap a 11 de 12 GB, e 5 JVMs de 8 GB já travaram o Mac. O que é leve pode ir junto (`core`, `server`, `sample-server`), com `memory_pressure` acima de 25% livre.
- O `./gradlew --stop` e a limpeza de processos param só o que você subiu: outra IA pode estar usando a mesma máquina. O simulador iOS ligado fica ligado.
- `./gradlew build` (2026-12-19): o `distTar`/`distZip` do `sample-server` colidia em `lib/runtime-desktop-1.13.0.jar` (o `org.jetbrains.compose.runtime:runtime-desktop` é um shim sem classes que depende do `androidx.compose.runtime:runtime-desktop`); a distribuição agora deixa o shim de fora. O `checkComposeUiTestConfigurationForWasmJs` do `sample-client:shared` (módulo sem testes) está desligado como no `mosaic-client`. O link release do framework iOS do sample leva mais de uma hora.
- zsh: globs sem aspas (`--include=*.kt`) falham; no macOS `sed -i ''`.

## Escrever testes de UI

- **Deadlock em teste com compose ui-test**: com `mainClock.autoAdvance = false`, `runBlocking { channel.broadcast(...) }` na thread de teste trava (o `MutableSharedFlow` sem buffer suspende o `emit` até o coletor receber, e o coletor só roda quando essa mesma thread avança o relógio). Dispare o broadcast de outra thread (`CoroutineScope(Dispatchers.Default).launch { ... }`) e espere um instante.
- `onEvent` recebe `EventSchemaHolderUIEvent` a cada trigger de um tile, com `events` vazio quando nenhum evento ouve; filtre antes de afirmar.
- Cada teste é **um único** `runComposeUiTest` devolvido pela função, com todos os asserts dentro: no Wasm ele devolve uma promise, e um teste que o chama num corpo de bloco passa sem verificar nada.
- No Android, dialog e popup são janelas próprias: capture o nó `isDialog()`/`isPopup()`, não a raiz, e meça com `positionOnScreen`.
- Os testes do Android host do `mosaic-client` rodam no SDK 36 (`src/androidHostTest/resources/robolectric.properties`): no SDK 37 o Robolectric 4.18.1 deixa de desenhar campo de texto de linha única a partir do segundo do processo. Subir quando o Robolectric corrigir.
- O `mosaic-client` declara `binaries.executable()` no `wasmJs` porque o guard `checkComposeUiTestConfigurationForWasmJs` exige isso para empacotar o Skiko com os testes de UI (CMP-4906).
- Os testes de `commonTest` em `dev.catbit.mosaic.client.application` ficam fora do Wasm: o `waitUntil` do browser trava a thread de que o app precisa.
- O `FileProvider` guarda as pastas num cache estático, que no Robolectric aponta para o diretório de um teste já encerrado: `hostActivity()` limpa esse cache. Os ids do `ShadowDownloadManager` começam em 0.
- Nos testes de iOS não há app: `UIScreen` mede 0x0, `UIApplication` não abre links e pedir permissão sem a descrição de uso no `Info.plist` encerra o processo. Isso se confere no app de exemplo, no simulador.
- No emulador, o grafo do Koin sobrevive à activity: sem `stopKoin()` entre os testes, o seguinte mostra a tela do anterior.
- No Android, `WindowInsets.Ime` só funciona com a activity edge-to-edge e `android:windowSoftInputMode="adjustResize"`; sem isso o sistema também sobe a janela e o conteúdo sobe duas vezes (2027-01-01).
- Seleção de texto por toque quebra no Robolectric (a lupa do Android fica sem `Surface`): o `SelectionContainerTileTest` seleciona com o mouse.
- Sheet com meia altura no iOS (2026-12-31): no teste, um arraste para cima de 256 px em 200 ms volta para o meio, e os mais lentos, mais curtos ou mais longos expandem. Só no iOS, nos dois sheets do Material; o teste arrasta em 1 s. Não verificado num aparelho.

## Banco e Web

- Room 3 no Wasm (2026-12-22): o `close()` do `RoomDatabase` não suspende e fica em espera ativa até acabar a atualização do `InvalidationTracker` que toda escrita dispara em segundo plano; na única thread do browser ela nunca acaba e a página congela (Karma: "ping timeout"). Teste que fecha o banco usa `closeWhenIdle()` (`TestStorage.kt`), que pega a conexão única antes de fechar. O app nunca fecha o banco.
- Worker SQLite no Wasm (2026-12-22): nem o Room nem o `WebWorkerSQLiteDriver` encerram o `Worker`; com ~120 vivos o SQLite não abre mais banco (`SQLITE_CANTOPEN`) ou o teste trava. O worker agora é um `single` do Koin com `onClose { terminate() }`. O `worker.js` ignorava `close` do id 0 (teste por valor verdadeiro); corrigido na 1.0.1, coberto por `SqliteWasmWorkerTest`.
- O Kover não filtra o `throw` que o compilador gera num `when` exaustivo dentro de um composable: ponha o `when` numa função comum. O corpo de uma função `inline` nunca aparece como executado.

## Compose e tiles

- Filho que mede sob demanda (listas e grades lazy, paginadores, carrosséis) com largura `Flex` dentro de `FlexBox` derruba a tela: o Compose pede uma medida intrínseca que o `SubcomposeLayout` não dá. Limite do Compose, documentado no catálogo.
- `AddTiles`, `RemoveTiles`, `ReplaceTiles` e `WipeTiles` funcionam só em tiles container, por decisão: os que têm um `TileHolder` cujo `getTileSchema()` lê a mesma lista `tiles` que eles alteram (28 tiles e a tela, travados pelo `ChildrenTileHoldersUpdateTest`). Num tile com slots (`Popup`, app bars, drawers) não é defeito.
- Todo renderer que desenha filhos usa `ProvideParentScope`: um escopo de layout só vale para o filho direto (`ParentScopeTest`).

## Showroom no browser

- O log do showroom de uma transição mostra só o último trigger; `cancel` seguido de `start` é invisível. Para observar cancelamento, use uma linha própria ("Cancelled: yes").
- No client Wasm, a rolagem por `mouse.wheel` é suavizada e atrasada; espere ~1,5 s entre rolagens e confira com um screenshot antes de clicar.
- Showroom: um editorial com `replacesVariations = true` e sem `variations` esconde as demos do detail builder. Eram 14 funções editoriais (containers, coleções lazy e `NestedNavigationGraph`), corrigidas em 2026-12-31, junto com demos que não funcionavam por terem ficado sem revisão.
- Telas de detalhe do sample chamadas sem `?event=` respondem 500; o app sempre manda o parâmetro.
- Não rode `sample-server/tools/generate_showroom_catalog.py` por cima dos `ShowroomCatalogData*.kt`: eles foram melhorados à mão depois de gerados, e ele apaga isso (no `ListItem` somem 13 propriedades).
