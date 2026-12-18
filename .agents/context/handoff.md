# Handoff

O que não está derivável do código, escrito para qualquer agente (Claude, Codex, Gemini, humano) retomar sem precisar do histórico de uma conversa. A lista de itens abertos do projeto é o `ROADMAD.md` da raiz (o nome mantém o typo porque as changes arquivadas o citam); as regras estão no `AGENTS.md`. Este arquivo guarda o que falta para retomar: decisões já tomadas, ordem das próximas changes, pendências e armadilhas. Atualize-o ao fechar cada change.

Fluxo de trabalho: cada item abaixo é uma change do OpenSpec (`openspec/`). `opsx:propose <nome>` cria proposal, specs, design e tasks; `opsx:apply` implementa marcando cada checkbox em `tasks.md`; `opsx:archive` arquiva. As specs vigentes ficam em `openspec/specs/`, as changes concluídas em `openspec/changes/archive/`.

## Concluído

| Change | O que entregou |
|---|---|
| `files-sandbox` | Raiz de arquivos do client isolada do banco (`files/` e `databases/`), contenção de caminho em `commonMain`, migração dos dados legados. |
| `animation-tiles` | Tiles `AnimatedTransform`, `AnimatedVisibility`, `AnimatedContent`; events `PlayAnimation`, `PauseAnimation`, `ResumeAnimation`, `StopAnimation`, `SeekAnimation`; triggers `OnAnimationStart/End/Repeat/Cancel`; helpers `pulse()`, `spin()`, `shake()`, `fadeThrough()`. Contagens: 89 tiles e 74 events. |
| `animate-size` | Campo `animateSize` (spec) em `AnimatedVisibility` e `AnimatedContent`: o tamanho medido anima e empurra os tiles vizinhos. Vertical, ancorado no topo, com clip. |
| `mosaic-server-test` | Módulo JVM de testes de backend: o `mosaic-client` real offscreen contra o servidor em memória, perfis de device/rede/recursos em tempo virtual, timeline, goldens e validadores sem client. Também: `MosaicRuntimeObserver`, test tags em todos os renderers (Regra 12) e a skill `skill/mosaic-server-test/`. Specs `server-test-session`, `test-device-profile`, `test-device-resources`, `test-network-profile`, `test-screenshots`, `test-server-assertions`. Detalhes na seção abaixo. |

Versão do projeto: **2.0.1**. Não subir sem pedido explícito.

### Pendências das changes concluídas

- `animate-size` foi arquivada com 2 tasks abertas: observar o `ExpandIn` sozinho no Wasm (1.1) e ver as demos novas em 390x844 (7.2). A navegação por coordenadas no layout mobile do client Wasm é instável (o canvas não expõe DOM).
- O link do framework iOS (`:sample-client:shared:linkDebugFrameworkIosSimulatorArm64`) nunca foi rodado para `animation-tiles`; só o compile do klib.
- `OnAnimationRepeat` e o seek no meio de transições de `AnimatedVisibility`/`AnimatedContent` têm cobertura de teste menor que o `AnimatedTransform`.

## Notas de `mosaic-server-test` (arquivada em 2026-12-18)

Change arquivada em `openspec/changes/archive/2026-12-18-mosaic-server-test/`. A próxima change é `kover-coverage` (abaixo).

O que é: módulo JVM `mosaic-server-test`, `testImplementation` do backend, que roda o `mosaic-client` real offscreen (compose ui-test no Desktop, `java.awt.headless=true`) contra o backend em memória (`ktorServer { module() }` via `ktor-server-test-host`, ou `lambdaServer { ... }`), com JSON real dos dois lados. API completa, receitas, fluxo de goldens, armadilhas e limitações: `skill/mosaic-server-test/SKILL.md` (todo snippet dela roda em `SkillSnippetsTest`). O `sample-server` usa o módulo nos próprios testes (`SampleFlowTest`, `SampleGraphDeepLinksTest`, `SampleScreensValidTest`, que valida todas as telas do showroom).

Decisões que não estão óbvias no código:

- **Tempo virtual**: `VirtualClock` só governa a rede simulada (latência, banda em blocos, `TimeoutsSchema`); o `waitForIdle` pula de uma espera pendente para a próxima. Coisas que usam `delay` real (o atraso de 1 s antes do grafo inicial, `StartCountdownTimer`, `StartTimeLoop`, rotas do Ktor) levam tempo real: por isso existe `waitUntil`.
- **Ociosidade**: sem eventos rodando (vindos do `MosaicRuntimeObserver`), sem request pendente, e nada mudou por 100 ms; teto de tempo real `idleTimeoutMillis` (15 s) que falha listando eventos e requests.
- **Headers de plataforma** vêm do `DeviceProfile`: o transporte reescreve os `x-mosaic-*` de tela, densidade, plataforma, device, locale e dark mode em cada request.
- **Sessões serializadas** na JVM por um lock global; `close()` manda o app para o background antes de desmontar (evita evento rodando depois do `stopKoin`).
- **Goldens** por sistema (`mosaic-goldens/<os>/`); gravação com `MOSAIC_RECORD=true` (o `-D` do Gradle não chega à JVM de teste, verificado).
- No `mosaic-client`: `MosaicRuntimeObserver` (opcional, sem binding por padrão), test tags em todos os renderers (Regra 12), e `Platform.jvm.kt` devolve `unknown` para tamanho/densidade de tela quando headless (antes lançava `HeadlessException` e todo request falhava; correção aprovada em 2026-12-17).

Achados (reportados, não contornados):

- `Platform.device` e `Platform.darkMode` no JVM usam `Runtime.exec` com o comando inteiro como programa: sempre "Unknown JVM Device" e `false`. Não corrigido.
- `ScreenTileSchema` declara só `OnSystemBroadcast` em `@Triggers`, mas o renderer dispara `OnDisplay`, `OnScreenStart`, `OnScreenStop`, `OnResume` e `OnPause`, e o schema não está no `BuiltInTriggerRegistry`. Não corrigido; por isso o validador não checa eventos da tela.
- `CancelEvents` disparava `OnFailure` sem declarar em `@Triggers` (KDoc e catálogo já diziam). Corrigido.
- Showroom: demos duplicadas na mesma página (`DockedSearchBar`, `ExpandedFullScreenSearchBar`, `NavigateUp` com dois navigators `nul_nav`) e um ramo `inline()` morto no reset do `UploadFile`. Corrigidos e vistos no Wasm em 1440x900 e 390x844.
- O cache de telas no Room conta contra a cota de disco: uma cota pequena faz a tela falhar ao carregar.
- Insets não se aplicam no Desktop; itens de `ButtonGroup` e links de `RichText` não têm tag (exceções da Regra 12).
- Telas de detalhe do sample chamadas sem `?event=` respondem 500 (o app sempre manda o parâmetro).
- Os renderers customizados do sample (`CodeViewer`, `AdaptiveNavigation`) não tinham test tags (Regra 12). Corrigido, com teste no `SampleFlowTest`.
- No layout de rail (janela larga) o `AdaptiveNavigation` do sample não aplicava `style` nem `visibility`: o `Row` raiz não recebia o `outerModifier` que os outros dois layouts recebem. Corrigido (2026-12-18), visto no Wasm em 1440x900 e 390x844.
- Os templates de Holder do `AGENTS.md` usavam `override fun get()`, mas o contrato real é `getTileSchema()`/`getEventSchema()` (com `immutableMapTo`). Corrigido; os holders do `CustomComponentsSnippetsTest` seguem o template e compilam.

## Futuro: tópico "Testing" no showroom

Pedido do mantenedor (2026-12-17): uma entrada nova no navrail do showroom, no nível de Tiles/Events/Mechanisms, só sobre testes. É complexa e vira uma change própria (`showroom-testing`, no `ROADMAD.md`), depois de `mosaic-server-test`; a skill `skill/mosaic-server-test/` é o ponto de partida do conteúdo. Precisa cobrir o `mosaic-server-test` e as test tags: todo tile leva `testTag(id)` e todo item com id leva `itemTestTag(tileId, itemId)` (Regra 12 do `AGENTS.md`), com as exceções de `ButtonGroup` (itens sem `modifier` no M3) e `RichText` (links são trechos de texto).

## Próxima change: `kover-coverage`

Plugin `org.jetbrains.kotlinx.kover` (conferir a versão na fonte oficial) em `mosaic-core`, `mosaic-server`, `mosaic-ksp`, `mosaic-client` e `mosaic-server-test`; `mosaic-gradle-plugin` se couber. Meta: **100% da lógica comum e dos Composables**. Fora da conta, com lista justificada num único lugar: `expect/actual` de plataforma (`iosMain`, `wasmJsMain`, `androidMain`, `PlatformFileHandler`, `MosaicRoomDatabaseConstructor`), código gerado (`$serializer`, KSP, Room) e `@Preview`. Primeiro um relatório de baseline por módulo para dimensionar; depois burn-down na ordem core, server, ksp, client (lógica), client (renderers/events). Gate `koverVerify` no CI e `make coverage`. Vem depois de `mosaic-server-test` para não escrever teste duas vezes.

## Regras de conduta combinadas com o mantenedor (Rodrigo, pt-BR)

- Não arquivar nem commitar sem pedido explícito. Não subir versão.
- Mostrar a abordagem e esperar aprovação antes de gerar código em cenário não óbvio (Regra 6).
- Conflito de nome entre schema e Compose, ou campo com o mesmo propósito de outro: parar, explicar e sugerir; sem convenção de prefixo.
- Nunca mudar mecanismos existentes (`NetworkParametersHolder`, `navigationData`) para resolver uma feature; usar a camada da feature e discutir antes.
- KDoc só com comportamento lido no código, sem seções de "Notes" apontando problemas; achados vão num relatório no fim.
- Showroom: o `Button` é a referência de qualidade; 3 casos de uso compostos, concepts, use/avoid com motivo; não cortar escopo por volume. Um lote de trabalho = uma categoria do hub; só reportar quando todos os itens dela estiverem prontos.
- Nunca procurar em `~/.gradle/caches`; inferir tipos de libs pelo código do projeto.
- Ao fim de cada teste, matar só os processos que você mesmo subiu (java, gradle, chrome); o Mac já travou com 5 JVMs de 8 GB.
- Relatar só o que foi visto rodando; achado que contradiz o texto corrige o texto, bug do framework é reportado, nunca contornado em silêncio.

## Como verificar o showroom no browser

1. `make dev-up` (sample-server :5090 e client web :5080; logs em `build/dev-logs/`). Depois de mudar código do server é preciso reiniciar o processo da porta 5090; o client Wasm recompila sozinho (`--continuous`, ~30 s).
2. Playwright com o pacote npm **fora do repositório** e Chromium em cache; o client Wasm é desenhado em canvas, então a navegação é por coordenadas e screenshots (clique no ícone da rail em 1440x900; o menu hambúrguer em 390x844). `crossOriginIsolated` é necessário para os workers do OPFS.
3. Toda demo é testada em 1440x900 e 390x844: caso feliz, vazio, repetição e reset (Regra 11). Para animações, amostrar vários frames com screenshots pequenos (clip + jpeg) em vez de um frame só.
4. `make dev-down` ao fim.

## Armadilhas já pagas

- **Deadlock em teste com compose ui-test**: com `mainClock.autoAdvance = false`, `runBlocking { channel.broadcast(...) }` na thread de teste trava (o `MutableSharedFlow` sem buffer suspende o `emit` até o coletor receber, e o coletor só roda quando essa mesma thread avança o relógio). Dispare o broadcast de outra thread (`CoroutineScope(Dispatchers.Default).launch { ... }`) e espere um instante.
- `onEvent` recebe eventos com lista vazia (`EventSchemaHolderUIEvent(events=[])`) mesmo sem filhos; filtre antes de afirmar.
- `./gradlew ... -q | grep` que não imprime nada **não prova** que os testes passaram: confira os XMLs em `build/test-results/`.
- zsh: globs sem aspas (`--include=*.kt`) falham; no macOS `sed -i ''`.
- O log do showroom de uma transição mostra só o último trigger; `cancel` seguido de `start` é invisível. Para observar cancelamento, use uma linha própria ("Cancelled: yes").
- No client Wasm, a rolagem por `mouse.wheel` é suavizada e atrasada; espere ~1,5 s entre rolagens e confira com um screenshot antes de clicar.
