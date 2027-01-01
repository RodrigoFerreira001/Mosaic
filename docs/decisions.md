# Decisões

Decisões do mantenedor que valem para o projeto todo, com o motivo. Decisão de uma change fica no `design.md` dela (`openspec/changes/`, e em `archive/` depois). Não reabra uma decisão daqui sem um fato novo.

## Framework

- **Prioridade:** segurança, estabilidade e fidelidade ao Compose/Material 3. Propriedade nova espelha o parâmetro do Compose, com o default dele; toda cor usa `ColorSchema`; tipo compartilhado só quando o Compose compartilha.
- **Tile novo por composable irmão** (`ExtendedFloatingActionButton`, `VerticalPager`…), sem inchar o tile atual. `AlertDialog`, `ModalBottomSheet` e `BottomSheetScaffold` não viram tile: os events `Display*` cobrem. `Scaffold` e `Spacer` também não.
- **Conflito de nome** entre schema e Compose, ou campo com o mesmo propósito de outro: caso a caso com o mantenedor, sem convenção de prefixo.
- **Nomes de wire** normalizados para o nome da DSL só nos nós de topo (2.1.0). Os ~200 subtipos internos (`"solid_color"`, `"fadeIn"`…) ficam como estão.
- **Slot de um tile só** usa sempre o último tile do bloco.
- **`ScreenTileSchema` é interno:** não aparece em docs públicas nem no showroom. O `ClientTriggerRegistry` é `public` só porque o `mosaic-server-test` o lê.
- **`OnDismiss`** existe em dialog e sheets; popup, menu e tooltip ficam sem.
- **Diálogo** com `usePlatformDefaultWidth = false` (o default da DSL) se ajusta ao conteúdo, de 280 a 560 dp (2026-12-31).
- **Compressão de imagem** é implementação nossa (`extensions/ImageCompression*.kt`): a `cmp-imgcompress` era quebrada no Desktop e ignorava contratos.
- **`ttl` do cache:** no futuro, a cópia em cache é usada sem requisição; ausente ou vencido, o client pergunta ao servidor e o cache é só fallback.
- **Histórico do browser** usa `window.history` atrás de `BrowserApi`, não a `navigation3-browser`, cujo binding não é testável e perde a entrada sentinela no modo hierárquico.
- **Containers não lazy compõem todo filho** (`Column`, `Row`, `FlowRow`, `Grid`, `FlexBox`, `Card`, `Shimmer`): é do Compose. Quem precisa de virtualização usa `LazyColumn`/`LazyRow`.
- **`AssistChip` e `SuggestionChip` não têm estado de seleção**, pela spec do Material.

## `mosaic-server-test`

- **Tempo virtual**: `VirtualClock` governa a rede simulada (latência, banda em blocos, `TimeoutsSchema`) e, desde 2026-12-19, `StartCountdownTimer`/`StartTimeLoop`, via o binding `MosaicEventClock` do client. O `waitForIdle` pula só as esperas de rede; as dos timers andam só com `advanceTimeBy`, que caminha de espera em espera assentando o app (~0,2 s real por espera). Ainda levam tempo real: o atraso de 1 s antes do grafo inicial e as rotas do Ktor; para isso existe `waitUntil`.
- **Ociosidade**: sem eventos rodando (vindos do `MosaicRuntimeObserver`), sem request pendente, e nada mudou por 100 ms; teto de tempo real `idleTimeoutMillis` (15 s) que falha listando eventos e requests.
- **Headers de plataforma** vêm do `DeviceProfile`: o transporte reescreve os `x-mosaic-*` de tela, densidade, plataforma, device, locale e dark mode em cada request.
- **Sessões serializadas** na JVM por um lock global; `close()` manda o app para o background antes de desmontar (evita evento rodando depois do `stopKoin`).
- **Goldens** por sistema (`mosaic-goldens/<os>/`); gravação com `MOSAIC_RECORD=true` (o `-D` do Gradle não chega à JVM de teste, verificado).
- **Insets:** a sessão usa um construtor interno do Compose (`SkikoComposeUiTest` com `PlatformWindowInsets`). Ao subir o Compose, reveja-o.
- **Snippets do showroom de Testing** são regiões de testes reais, copiadas por `python3 sample-server/tools/generate_testing_snippets.py`; o `TestingGuideSnippetsSyncTest` falha se divergirem.

## Testes e cobertura

- **Cobertura (2026-12-21):** linha em 100% é gate em todos os módulos; no `mosaic-client`, o gate é o número exato de linhas que o Kover não conta ou que não têm como rodar (71), e só desce. Branch é 100% em `mosaic-server` e no plugin Gradle; em `core`, `client`, `ksp` e `server-test` fica no valor que testes de comportamento alcançam, travado e só subindo. Nenhum teste é escrito só para alcançar código gerado.
- **Exclusões do Kover** numa lista só, `coverageExclusions`, no `build.gradle.kts` da raiz.
- **Teste de mutação** fora: o plugin do PIT exige source sets Java, que módulos KMP não têm. O substituto é quebrar o código de propósito e ver o teste falhar.
- **Android roda no Robolectric; iOS, no simulador.** O emulador `mosaic_test` confere o que depende do sistema real: câmera, permissões, seletores, downloads (2026-12-23).

## Versões

- `2.0.0` saiu com a paridade; `2.0.1` com correções; `2.1.0` com `mosaic-server-test`, o guia Testing e três nomes de wire novos (`SimpleText`, `OnSelect`, `OnTimeTick`), então não lê o JSON de clientes `2.0.1`. Versão só sobe a pedido. Passos em [`releasing.md`](releasing.md).
