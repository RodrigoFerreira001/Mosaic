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
| `showroom-testing` | Aba Testing no showroom: 16 páginas de guia do `mosaic-server-test` com snippets compilados de testes reais. Junto, correções no framework achadas ao escrevê-la: tempo virtual para timers (`MosaicEventClock`), insets do device, nomes de wire normalizados, origem por tile e triggers sem ouvinte na timeline, ids fixos do `GetScreen` default, host da URL, tela de falha em `start()`, headers `osVersion`/`timezone`/`extraInfo`. |

Versão do projeto: **2.1.0** (bump em 2026-12-19). Não subir sem pedido explícito.

### Pendências das changes concluídas

- `animate-size` foi arquivada com 2 tasks abertas: observar o `ExpandIn` sozinho no Wasm (1.1) e ver as demos novas em 390x844 (7.2). A navegação por coordenadas no layout mobile do client Wasm é instável (o canvas não expõe DOM).
- O link do framework iOS (`:sample-client:shared:linkDebugFrameworkIosSimulatorArm64`) nunca foi rodado para `animation-tiles`; só o compile do klib.
- `OnAnimationRepeat` e o seek no meio de transições de `AnimatedVisibility`/`AnimatedContent` têm cobertura de teste menor que o `AnimatedTransform`.

## Notas de `mosaic-server-test` (arquivada em 2026-12-18)

Change arquivada em `openspec/changes/archive/2026-12-18-mosaic-server-test/`. A change em andamento é `kover-coverage` (abaixo).

O que é: módulo JVM `mosaic-server-test`, `testImplementation` do backend, que roda o `mosaic-client` real offscreen (compose ui-test no Desktop, `java.awt.headless=true`) contra o backend em memória (`ktorServer { module() }` via `ktor-server-test-host`, ou `lambdaServer { ... }`), com JSON real dos dois lados. API completa, receitas, fluxo de goldens, armadilhas e limitações: `skill/mosaic-server-test/SKILL.md` (todo snippet dela roda em `SkillSnippetsTest`). O `sample-server` usa o módulo nos próprios testes (`SampleFlowTest`, `SampleGraphDeepLinksTest`, `SampleScreensValidTest`, que valida todas as telas do showroom).

Decisões que não estão óbvias no código:

- **Tempo virtual**: `VirtualClock` governa a rede simulada (latência, banda em blocos, `TimeoutsSchema`) e, desde 2026-12-19, `StartCountdownTimer`/`StartTimeLoop`, via o binding `MosaicEventClock` do client. O `waitForIdle` pula só as esperas de rede; as dos timers andam só com `advanceTimeBy`, que caminha de espera em espera assentando o app (~0,2 s real por espera). Ainda levam tempo real: o atraso de 1 s antes do grafo inicial e as rotas do Ktor; para isso existe `waitUntil`.
- **Ociosidade**: sem eventos rodando (vindos do `MosaicRuntimeObserver`), sem request pendente, e nada mudou por 100 ms; teto de tempo real `idleTimeoutMillis` (15 s) que falha listando eventos e requests.
- **Headers de plataforma** vêm do `DeviceProfile`: o transporte reescreve os `x-mosaic-*` de tela, densidade, plataforma, device, locale e dark mode em cada request.
- **Sessões serializadas** na JVM por um lock global; `close()` manda o app para o background antes de desmontar (evita evento rodando depois do `stopKoin`).
- **Goldens** por sistema (`mosaic-goldens/<os>/`); gravação com `MOSAIC_RECORD=true` (o `-D` do Gradle não chega à JVM de teste, verificado).
- No `mosaic-client`: `MosaicRuntimeObserver` (opcional, sem binding por padrão), test tags em todos os renderers (Regra 12), e `Platform.jvm.kt` devolve `unknown` para tamanho/densidade de tela quando headless (antes lançava `HeadlessException` e todo request falhava; correção aprovada em 2026-12-17).

Achados (reportados, não contornados):

- `Platform.device` e `Platform.darkMode` no JVM usavam `Runtime.exec` com o comando inteiro como programa: sempre "Unknown JVM Device" e `false`. Corrigido (2026-12-18): `ProcessBuilder` com os argumentos separados; `PlatformJvmTest` compara com `sysctl`/`defaults` no macOS.
- `ScreenTileSchema` declara só `OnSystemBroadcast` em `@Triggers`, mas o renderer dispara `OnDisplay`, `OnScreenStart`, `OnScreenStop`, `OnResume` e `OnPause`, e o schema não está no `BuiltInTriggerRegistry`. Corrigido (2026-12-18): `@Triggers` completo e `@SerialName("Screen")`; o `mosaic-client` aplica o `mosaic-ksp` a si mesmo e gera `ClientTriggerRegistry`, que o `assertValidEventChains` usa para checar os eventos da tela e os `initialEvents`/`failureEvents` de uma entry aninhada.
- Nomes de wire normalizados para o nome da DSL (2026-12-19), só nos nós de topo: tile `SimpleText` (era `"Text"`), trigger `OnSelect` (era `"OnSelected"`) e `OnTimeTick` (classe e wire eram `OnCountdownTimerTick`; a factory já era `onTimeTick()`). Os ~200 subtipos internos (`"solid_color"`, `"fadeIn"`…) ficaram como estão, por decisão do Rodrigo. Quebra o wire com clientes 2.0.1 publicados.
- `ScreenTileSchema` segue interno: não aparece em docs públicas nem no showroom; o `ClientTriggerRegistry` gerado é `public` só porque o `mosaic-server-test`, outro módulo, o lê.
- `CancelEvents` disparava `OnFailure` sem declarar em `@Triggers` (KDoc e catálogo já diziam). Corrigido.
- Showroom: demos duplicadas na mesma página (`DockedSearchBar`, `ExpandedFullScreenSearchBar`, `NavigateUp` com dois navigators `nul_nav`) e um ramo `inline()` morto no reset do `UploadFile`. Corrigidos e vistos no Wasm em 1440x900 e 390x844.
- Insets: corrigido (2026-12-18). A sessão roda num `SkikoComposeUiTest` construído com um `PlatformWindowInsets` (API interna do Compose, `@InternalComposeUiApi`/`@InternalTestApi`) que lê `DeviceProfile.insets`: topo = status bar, base/início/fim = navigation bar, os quatro = system bars; segue a troca de device e o `rotate()`. Ao subir o Compose, rever esse construtor.
- Pitfalls que eram limitações do framework, corrigidos no Mosaic em 2026-12-19 (aprovados pelo Rodrigo; o comportamento visível de um app não muda):
  - **Origem por tile**: o client informa o tile dono de cada evento (`EventSchemaHolderUIEvent.originTileId` → `EventManager.runEvents(originTileId)` → `MosaicRuntimeObserver.onEventStarted(screenId, event, originTileId)`, sobrecarga com default). Antes a timeline creditava ao último tile que disparou o mesmo trigger. Os eventos da própria tela vêm do tile raiz `mosaic::root`; `Origin.Screen` só sobra para um evento rodado inline que não é filho de quem o roda (alvo de `TriggerEvent`).
  - **Trigger sem ouvinte**: `TileRenderingScope.triggerEvent` emite o `EventSchemaHolderUIEvent` sempre (com `trigger`, e `events` possivelmente vazio); o holder só roda eventos se houver algum, mas o observer sempre ouve. A timeline agora mostra todo `OnScreenStart`/`OnResume`/`OnPause`/`OnScreenStop` do `mosaic::root`, inclusive a troca da tela de carregamento pela de conteúdo (Pause, ScreenStop, Display, ScreenStart, Resume no meio do start de uma tela).
  - **Ids fixos** no `GetScreen`/`ChangeScreenState` default de `entry` (raiz e `NestedNavigationGraph`): `"<screenId>::getScreen"` e `"<screenId>::changeScreenState"`.
  - **Host da URL**: `RecordedRequest.host`/`TestRequest.host`; `lambdaServer.route(method, path, host)`; o `ktorServer` repassa o `Host`, então `host(...)` do Ktor funciona. Os requests do próprio client têm host `mosaic.test`.
  - **Tela de falha em `start()`**: `MosaicApplication` marca a tela de falha com `APP_FAILURE_TEST_TAG` e o botão com `APP_FAILURE_RETRY_TEST_TAG` (`TileTestTags.kt`); `start()`/`killAndRestore()` param quando o botão habilitado aparece, qualquer que seja a causa (cota de 20 000 bytes incluída).
  - **Headers do host**: `DeviceProfile.osVersion`, `timezone` (vira também o fuso padrão da JVM na sessão; id desconhecido é rejeitado) e `extraInfo` escrevem `x-mosaic-os-version`, `x-mosaic-timezone` (`"<offset>|<id>"`) e `x-mosaic-extra-info` (`"(k, v), (k, v)"`); `null` mantém o valor da JVM.
- Itens de `ButtonGroup` e links de `RichText` não têm tag (exceções da Regra 12).
- Telas de detalhe do sample chamadas sem `?event=` respondem 500 (o app sempre manda o parâmetro).
- Os renderers customizados do sample (`CodeViewer`, `AdaptiveNavigation`) não tinham test tags (Regra 12). Corrigido, com teste no `SampleFlowTest`.
- No layout de rail (janela larga) o `AdaptiveNavigation` do sample não aplicava `style` nem `visibility`: o `Row` raiz não recebia o `outerModifier` que os outros dois layouts recebem. Corrigido (2026-12-18), visto no Wasm em 1440x900 e 390x844.
- Os templates de Holder do `AGENTS.md` usavam `override fun get()`, mas o contrato real é `getTileSchema()`/`getEventSchema()` (com `immutableMapTo`). Corrigido; os holders do `CustomComponentsSnippetsTest` seguem o template e compilam.

## Tópico "Testing" no showroom (`showroom-testing`, arquivada em 2026-12-19)

Aba **Testing** no navrail do showroom (`HomeEntries.Testing`), com 16 páginas de guia em `sample-server/.../screens/testing/` (hub com grupos Start here, Driving the app, The simulated device, Observing, Without the app, Extending). Não roda teste nenhum no app: cada snippet de código das páginas é uma região `// region <página>/<nome>` de um teste real em `sample-server/src/test/.../testing_guide/` (ou do `CustomComponentsSnippetsTest` do `mosaic-server-test`, que precisa do plugin do Compose), copiada para `TestingSnippets.kt` por `python3 sample-server/tools/generate_testing_snippets.py`. O `TestingGuideSnippetsSyncTest` falha se uma região mudar sem regenerar, se um snippet ficar sem página ou se o setup divergir do README. Saídas mostradas (`TestingOutputs.kt`) são asseridas pelos testes. Ao mudar a API do `mosaic-server-test`: ajustar o teste da região, regenerar e reler a página.

- O cache de telas e o banco contam contra a cota de disco: com 20 000 bytes desde o início o app mostra a tela de falha logo após `/version`, e desde 2026-12-19 `start()` volta nela; 40 000 já basta. Documentado em Pitfalls.
- Corrigido (2026-12-18): a janela de teste nasce com o maior lado entre o device inicial e os presets, e cresce (`ComposeScene.size`) para um device maior atribuído depois. A surface de captura do Compose não cresce, então `capture()`/goldens de um device maior que a janela inicial falham com mensagem clara.
- Corrigido (2026-12-18): `koin-core`, `filekit-core`, `material3` e `components-resources` são `api` no `mosaic-client` (aparecem em `MosaicApplication`, `PlatformFile` do `MosaicFileSystem`, `DrawableResourcesHolder`).
- Corrigido (2026-12-18): `koin-core`, `material3` e `components-resources` são `api` no `mosaic-server-test` (aparecem em `additionalKoinModule`/`koinModule`, `themeColor` e `drawableResources`/`drawables`).

## Change em andamento: `kover-coverage`

Artefatos em `openspec/changes/kover-coverage/`. Objetivo: o framework inteiro testado nas quatro plataformas (JVM, Android, iOS, Wasm) além do código comum; cobertura com Kover e checagem de completude por nome. Teste de mutação ficou fora por decisão do Rodrigo (2026-12-21): o plugin Gradle do PIT exige os source sets Java, que os módulos KMP não têm. Sem device físico nem emulador: Android roda no Robolectric, iOS no simulador. KISS: nada de infraestrutura além do necessário; o que não souber, perguntar ao Rodrigo.

**Plataformas (2026-12-20).** O runtime do simulador iOS foi instalado com `xcodebuild -downloadPlatform iOS` (iOS 26.3). Tarefas por plataforma, confirmadas rodando:

| Plataforma | Tarefa | Onde ficam os testes próprios |
|---|---|---|
| JVM | `jvmTest` | `src/jvmTest` |
| Android (Robolectric) | `testAndroidHostTest` | `src/androidHostTest` |
| iOS simulador | `iosSimulatorArm64Test` | `src/iosTest` |
| Wasm (Chrome headless) | `wasmJsTest` (resultados em `wasmJsBrowserTest`) | `src/wasmJsTest` |

Os testes de UI comuns estendem `dev.catbit.mosaic.client.test.PlatformUiTest` (`expect abstract class`, com o `@RunWith(RobolectricTestRunner::class)` só no `actual` do Android host), como manda a doc do Compose Multiplatform. O `mosaic-client` declara `binaries.executable()` no `wasmJs`: é o que o guard `checkComposeUiTestConfigurationForWasmJs` exige para empacotar o Skiko com os testes de UI (CMP-4906); os metadados de publicação do `wasmJs` ficaram idênticos antes e depois. Os testes do Android host do `mosaic-client` rodam no SDK 36, fixado em `src/androidHostTest/resources/robolectric.properties`: no SDK 37 o Robolectric 4.18.1 deixa de desenhar campo de texto de linha única a partir do segundo do processo. Subir quando o Robolectric corrigir.

Primeira rodada nas quatro plataformas: `mosaic-core` 206/206 em cada; `mosaic-client` 686 no JVM (comum + JVM) e 130/130 no Android host, iOS e Wasm.

**Kover 0.9.11.** Plugin nos seis módulos (o `mosaic-gradle-plugin` no build dele) e a raiz agregando os cinco do build principal. Variantes por módulo KMP: `Jvm`, `Android` e o total (sem sufixo), que soma `jvmTest` e `testAndroidHostTest`. O `koverVerify` roda no `check`. Exclusões numa lista só, em `build.gradle.kts` da raiz (`coverageExclusions`): `_Impl` do Room, `generated.resources` do Compose, os dois registries gerados pelo KSP e `@Preview` (incluindo `Preview$Container`, que é onde o compilador guarda um `@Preview` repetido). Os `$$serializer` o Kover já ignora sozinho.

**Baseline de cobertura (2026-12-20, com as exclusões):**

| Módulo | Linha | Branch | Mínimo fixado (linha / branch) |
|---|---|---|---|
| `mosaic-core` | 63,6% (3150/4953) | 29,7% (2756/9284) | 63 / 29 |
| `mosaic-ksp` | 0% (0/67) | 0% (0/72) | 0 / 0 |
| `mosaic-server` | 67,4% (6337/9409) | 55,5% (193/348) | 67 / 55 |
| `mosaic-client` | 50,7% (7603/15002) | 37,9% (2861/7542) | 50 / 37 |
| `mosaic-server-test` | 86,2% (1056/1225) | 69,3% (445/642) | 86 / 69 |
| `mosaic-gradle-plugin` | 70,1% (136/194) | 53,3% (24/45) | 70 / 53 |
| agregado | 67,6% (20734/30660) | 41,9% (7529/17916) | 67 / 41 |

Branches do `mosaic-core`: quase todos estão nos construtores que o compilador gera, um branch por parâmetro com default, no construtor de defaults e no de desserialização ("campo ausente no JSON → default"). São alcançáveis por teste (desserializar cada schema com e sem cada campo) e correspondem a comportamento real, então não entram na lista de exclusões. Decisão do Rodrigo (2026-12-21, revista no mesmo dia depois da medição): linha é gate rígido em 100% em todos os módulos; branch é 100% em server e plugin Gradle. No core, no client, no ksp (decidido na 2.2) e no server-test (decidido na 2.4), branch fica no valor que os testes de comportamento alcançam com o JSON do Mosaic, travado e só subindo. Medido em `ButtonColorsSchema`: testes com o JSON do Mosaic (campo presente e ausente, ida e volta) cobrem 17 de 34 branches; outros 16 só com `Json { encodeDefaults = false }`, configuração que o `MosaicSerializer` nunca usa (código de escrita gerado pelo kotlinx.serialization). Nenhum teste é escrito só para alcançá-los.

Os 20 pacotes com mais linhas descobertas: `client/extensions` (496), `server/builder/event/builders/data` (391), `server/builder/style` (357), `server/builder/tile/builders/grouping` (338), `client/ui/composables/scrollbar` (301), `client/.../events/data/evaluate_data` (184), `client/ui/sdui/foundation/tiles/manager` (176), `server/builder/event/builders/networking` (174), `core/data/schemas/event/events/data` (160), `server/builder/event/builders/tiles` (153), `client/data/data_sources/network` (142), `client/.../tiles/search/expanded_full_screen_search_bar` (116), `client/.../events/theme/set_theme` (116), `server/builder/animation` (113), `core/data/schemas/tile/style` (105), `server/builder/event/builders/theme` (104), `client/data/repository` (93), `client/.../tiles/buttons/split_button` (89), `client/.../events/data/get_data` (85), `client/.../tiles/buttons/extended_fab` (84).

**Progresso.**

- **2.1 `mosaic-core` (2026-12-21):** 1.043 testes, passando nas quatro plataformas. Linha 100% (4948/4948), branch 51,5% (4794/9310); mínimos 100 / 51, e o `koverVerify` falha ao tirar um único teste. Os 438 schemas têm um teste de contrato por família (`<Schema>ContractTest`), gerado uma vez a partir das declarações por um script descartável, revisado e comitado como teste normal: monta o schema com todo campo fora do default, confere as chaves do JSON e a ida e volta pelo serializer do fio (polimórfico para tile, event e trigger, o que pega registro faltando no `MosaicSerializer`), decodifica um payload só com os campos obrigatórios contra os defaults escritos por extenso e confere o nome de fio de cada valor de enum. Enum sem `@Serializable` passa por um holder `@Serializable` do teste, porque `serializer<E>()` não existe para ele em Native e Wasm. Visto falhando ao quebrar um `@SerialName`, um registro, um default e o nome de fio de um enum. Os defaults foram cruzados com os catálogos: 416 comparáveis, nenhuma divergência. O resto (extensões, serializers, `UseCase` e o dispatcher de IO em cada plataforma, modelos, triggers) é escrito à mão. Branches que faltam: todos nos construtores gerados pelo compilador, mais o corpo do `withNotNull` (`inline`, o Kover nunca o vê rodar).
- **Achados do core corrigidos com aprovação do Rodrigo:** o `fun main()` de rascunho em `mosaic-core/src/jvmMain/.../domain/base/main.kt`, publicado no jar, foi apagado; `SizeSchema.Behavior` e `ArrangementSchema` perderam o `@Serializable`, porque o serializer selado deles lançava exceção (Horizontal e Vertical repetem nomes de fio) e nenhum campo os usa; o fio não mudou (suítes do core e do client passam). `$DefaultImpls` entrou nas exclusões: o Kotlin os gera para chamadores Java e Kotlin antigo; código Kotlin chama o método da interface.
- **2.2 `mosaic-ksp` (2026-12-21):** 11 testes com kotlin-compile-testing (`dev.zacsweers.kctfork:ksp` 0.14.0, feito para Kotlin 2.4.20 e KSP 2.3.12), escolhido porque a doc do KSP 2.3 só documenta a linha de comando. As fixtures compilam de verdade, no processo, com o `mosaic-core` real no classpath; o teste carrega o registry gerado e confere os nós, e confere a mensagem de cada caso inválido. A tarefa de teste do módulo roda com Java 21 (a lib exige 17+ e as classes JVM do `mosaic-core` são 21); o jar publicado continua Java 11. Linha 100%, branch 71% (mínimos 100 / 71): por decisão do Rodrigo, o branch do ksp fica no alcançado, porque o que falta são `?.`/`as?` defensivos sobre a API do KSP que Kotlin válido não alcança. Achado corrigido com aprovação: um trigger nomeado por `typealias` derrubava o build com mensagem enganosa ("no @SerialName"); agora é recusado com mensagem clara. README, `architecture.md`, a skill `mosaic-client` e o KDoc de `@Triggers` listam as recusas (incluindo o nome de fio repetido, que já era recusado e não estava documentado).
- **2.3 `mosaic-server` (2026-12-21):** 585 testes. Linha 100% (9407/9407), branch 100% (334/334), mínimos 100 / 100. Cada DSL de tile ganhou dois testes: todo parâmetro fora do default, comparado com o schema esperado escrito por extenso (o esperado vem dos campos do schema do core, não do `build()` do builder); e só os obrigatórios, conferindo os defaults. Os testes por pacote (`<Pkg>TileParametersTest`) foram gerados uma vez por script descartável e revisados. Events, helpers, estilo, animação, Screen/Graph e escopos de item foram escritos à mão. Duas rodadas de sabotagem (19 mutações) pegaram tudo, depois de reforçar o oráculo dos helpers de valor.
- **2.4 `mosaic-server-test` e plugin Gradle (2026-12-21):**
  - **Plugin:** 31 testes, linha e branch 100% (mínimos 100 / 100). A ligação do plugin é testada com `ProjectBuilder`, no processo, porque o daemon do TestKit não é medido pelo Kover. O TestKit fica para o build de ponta a ponta.
  - **`mosaic-server-test`:** 215 testes mais 1 na task `recordEnvironmentTest` (roda com `MOSAIC_RECORD=true`, entra no `check`). Linha 100%, branch 98,6% (mínimos 100 / 98, por decisão do Rodrigo). Os 8 branches restantes estão listados no `design.md`:
    - 5 do compilador do Compose;
    - 1 de `awaitAppStarted`, que só sai com `sleep` real;
    - 2 do fallback de request sem `HttpTimeout`.
  - **Correções aprovadas:** timeout infinito agora é infinito, como no client real (antes virava 20 s), e `MosaicTile.requireInteraction()`, só usado por testes, saiu.
  - **Branches mortos:** reescritos sem mudar comportamento (lista no `design.md`).
  - **Falha vista uma vez, causa encontrada:** o `ScreenshotTest` "a recorded capture matches itself on the next run" falhou numa rodada completa ("no screen within 15000 ms, Requests: (none)").
    - **Causa:** o Mac entrou em sono ocioso (69 s, confirmados no `pmset -g log`) durante a classe.
    - **Reprodução:** um `kill -STOP` de 20 s no `start()` dá a mesma mensagem.
    - **Correção:** as esperas de tempo real da sessão passaram de `System.currentTimeMillis()` para `System.nanoTime()`, monotônico.
    - **Não verificado:** que o `nanoTime` também ignora o tempo de sono nesta máquina; o Rodrigo deu a investigação por encerrada.
- **Correções do server aprovadas pelo Rodrigo (quebram compatibilidade, sem alias deprecated):**
  - `PullToRefresh`: `tiles` passou a ser o último parâmetro; antes, a trailing lambda caía em `indicator`.
  - `keyboardOptions(howKeyboardOnFocus)` virou `showKeyboardOnFocus`.
  - Mensagens de erro: TopAppBar "at least one title" e DropdownList "must contain".
  - Slot de um tile só usa sempre o **último** tile do bloco, que já era a regra de TopAppBar, ListItem, SegmentedListItem, BottomAppBar, IconButton e Icon. Antes, SearchBar, DockedSearchBar e ExpandedFullScreenSearchBar (ícones), NavigationRail (header e footer), WideNavigationRail (header), NavigationDrawerItem (badge) e InputChip (avatar) pegavam o primeiro. O client renderiza o schema único que recebe, então a mudança fica só no builder. Isso também tirou os 7 branches mortos de `?.`.
  - KDoc, catálogo, skill e showroom foram atualizados.
- **3.1 `mosaic-client`, testes comuns (2026-12-21, em andamento, sem commit):** 52 testes saíram de `jvmTest` para `commonTest`; 17 ficam em `jvmTest` porque dependem de ferramenta da JVM. O harness de renderer e o de restauração foram copiados para `commonTest/.../test/support`; o `mosaic-server-test` não mudou. Cada teste é **um único** `runComposeUiTest` com todos os asserts dentro: no Wasm ele devolve uma promise, e um teste que o chamava num corpo de bloco passava sem verificar nada (confirmado com sabotagem). As variantes de um teste trocam o tile na mesma composição (`renderTile` devolve a troca; `tileTest`/`TileSwitcher`, `measureEach` e `anyTileRenderer` montam em cima disso). Resultado: JVM 693/693, iOS 547/547, Wasm 534/534 (os 13 testes de aplicação ficam fora do Wasm, porque o `waitUntil` do browser trava a thread que o app precisa), Android 520/547 (depois 547/547, abaixo). Bug do framework achado e corrigido com aprovação: `CancellableEventsHolder.cancelEventsOwnedBy` removia do mapa enquanto o percorria, o que no Native lança `ConcurrentModificationException`. Segunda rodada no Android (pedida pelo Rodrigo): corrigidos o blur que renderizava duas vezes, três testes que liam popup em coordenadas da janela principal (no Android popup é janela própria), o toque fora de popup (helper de teste `tapOutsidePopup`, que no Android entrega o `ACTION_OUTSIDE` como o sistema faz) e a tolerância de frame do delay de animação. As 27 restantes tinham duas causas, nenhuma do Mosaic (diagnóstico em `design.md`): (1) o Robolectric 4.18.1 no SDK 37 para de desenhar campo de texto de linha única depois do primeiro do processo; os testes do Android host rodam no SDK 36 (`src/androidHostTest/resources/robolectric.properties`, com o motivo); (2) no Android, capturar a raiz de outra janela devolve a janela principal; os testes de diálogo e popup capturam o nó `isDialog()`/`isPopup()`. Android 547/547. Falta fechar a 3.1 no `tasks.md` depois da revisão do Rodrigo.
- **3.2 `mosaic-client`, engine (2026-12-22, concluída, sem commit):** testes novos em `commonTest`, rodados nas quatro plataformas e vistos falhando com sabotagem. Cobrem `TilesManager`, `MosaicScreenStateHolder` (estados, eventos de UI, observer, broadcast), `EventRunningScope`, `BuilderScope`/`TileEventScope`, os dois data holders, `DataMailer`, `EventRunnerDataProcessor`, `NavigatorsHolder`, `NavigationLinkHandler`, a base `ScreenStateHolder` (efeitos, `Main` sem `immediate`, ciclo de vida), `TileRendererManager`, `MosaicScreen`, `MosaicTheme`/cores/modo, logger e o startup do app. O `BrowserNavigationBinderTest` saiu do `jvmTest` com tempo virtual, e o teste de recarga, que não passava pelo caminho de recarga, foi corrigido. Suporte novo: `mosaicTestKoin`, `TestScreen`, `ScriptedEvent`/`scriptedEvents`, `EngineFixtures`. Mudanças de produção aprovadas ou na linha das aprovadas, todas em `design.md`: mensagem do `removeTile` corrigida; `triggerEvents`/`getEventsByTrigger`/`TilesEventHolder` removidos; vínculo com o histórico do browser em `BrowserHistoryBinding` (expect/actual); previews e dependências de tooling removidos; default `data` de `EventManager.runEvent(s)` e default `where` de `TileHolder.addChild` removidos (sem chamador que os usasse; o de `addChildren` fica, o `replaceTiles` usa); ramo inalcançável do `NavigationLinkHandler` removido; `LazyColumnRenderingScope`/`LazyRowRenderingScope` apagados. O `throw` que o compilador gera num `when` exaustivo dentro de composable não é filtrado pelo Kover nem pelo JaCoCo: o `when` vai para uma função comum (`MosaicTheme`, `MosaicApplication`), ver `design.md`; os outros 45 `when` com esse `throw` estão em código ainda sem teste e são reavaliados quando cobertos. Pendente: o que só runner, renderer, camada de dados ou `actual` alcançam fica para 3.3–3.5 e 4.x (`PermissionResult`, exceções, `ActivityHolder`, `Scrollbar`, `Size`, `StyleEffects`, `StyledWith`, os `single` de rede/banco/repositório do `MosaicModules` (3.3), os `platformModule`, `MosaicApplication` 446–451 da transição de volta preditiva).
- **Suíte longa com o Mac em sono (2026-12-22):** duas rodadas completas do Wasm levaram 41 e 63 min, com 2 e 4 timeouts de 60 s em testes diferentes. O `pmset -g log` mostrou "Idle Sleep" dois segundos depois do início da primeira rodada: o processo só anda nos DarkWake de alguns segundos a cada ~15 min, e o timeout do Mocha conta tempo de relógio. Com o Mac acordado, a mesma suíte dá 649/649 em 108 s. Suítes longas rodam com `caffeinate -i`.
- **Convenção de nome do teste de `actual`:** `<base><Plataforma>Test.kt` (`UseCase.jvm.kt` → `UseCaseJvmTest.kt`), para não colidir com o teste comum de mesmo nome.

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
- `onEvent` recebe `EventSchemaHolderUIEvent` a cada trigger de um tile, com `events` vazio quando nenhum evento ouve; filtre antes de afirmar.
- `./gradlew build` (2026-12-19): o `distTar`/`distZip` do `sample-server` colidia em `lib/runtime-desktop-1.13.0.jar` (o `org.jetbrains.compose.runtime:runtime-desktop` é um shim sem classes que depende do `androidx.compose.runtime:runtime-desktop`); a distribuição agora deixa o shim de fora. O `checkComposeUiTestConfigurationForWasmJs` do `sample-client:shared` (módulo sem testes) está desligado como no `mosaic-client`. O link release do framework iOS do sample leva mais de uma hora.
- `./gradlew ... -q | grep` que não imprime nada **não prova** que os testes passaram: confira os XMLs em `build/test-results/`.
- zsh: globs sem aspas (`--include=*.kt`) falham; no macOS `sed -i ''`.
- O log do showroom de uma transição mostra só o último trigger; `cancel` seguido de `start` é invisível. Para observar cancelamento, use uma linha própria ("Cancelled: yes").
- No client Wasm, a rolagem por `mouse.wheel` é suavizada e atrasada; espere ~1,5 s entre rolagens e confira com um screenshot antes de clicar.
