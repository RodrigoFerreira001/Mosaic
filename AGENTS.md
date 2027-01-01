# Mosaic

Framework de **Server-Driven UI** em Kotlin Multiplatform: o backend descreve a tela como uma árvore de Tiles e Events, serializa em JSON, e o client a renderiza com Compose Multiplatform (Android, iOS, Desktop, Web).

Este arquivo é o mapa para qualquer agente de IA. Ele fica curto; o detalhe está nos arquivos apontados. O `CLAUDE.md` só o importa.

## Onde está cada coisa

| Preciso saber | Está em |
|---|---|
| O que está em andamento | `openspec list` e o `tasks.md` da change em `openspec/changes/<change>/`; as decisões dela, no `design.md` |
| O que vem depois, defeitos em aberto | `ROADMAP.md` |
| Como o framework funciona | `docs/architecture.md` |
| Por que algo é assim | `docs/decisions.md` |
| O que já deu errado aqui | `docs/pitfalls.md` |
| Como escrever teste | `docs/testing.md` |
| Páginas do showroom | `docs/showroom.md` |
| Referência de cada Tile e Event | `skill/mosaic-server/references/tiles.md` e `events.md` |
| Paridade com Material 3 | `docs/parity-matrix.md` |
| Versão e publicação | `docs/releasing.md` |
| Comportamento especificado | `openspec/specs/<capacidade>/spec.md` |
| Criar ou mudar Tile/Event | skill `.claude/skills/mosaic-component/SKILL.md` |
| Rodar testes e verificar | skill `.claude/skills/verify/SKILL.md` |

`skill/` guarda as skills **publicadas**, para quem usa o Mosaic. `.claude/skills/` é para quem o desenvolve. Se você não carrega skills sozinho, leia o `SKILL.md` indicado.

## Retomar o trabalho

1. `git status` e `git log --oneline -10`.
2. `openspec list`; na change ativa, leia `tasks.md` e as entradas do `design.md` que tocam a próxima tarefa.
3. Sem change ativa, o próximo item está no `ROADMAP.md`.

Ao terminar uma tarefa: marque o checkbox, registre a decisão no `design.md`, o defeito aberto no `ROADMAP.md` e a armadilha em `docs/pitfalls.md`. Não crie arquivo de handoff ou de progresso.

## Módulos

| Module | Role |
|---|---|
| `mosaic-core` | Foundation compartilhada. Define todos os Schemas (contratos), modelos base, respostas e o serializer polimórfico (`MosaicSerializer`). Usado por server e client. |
| `mosaic-server` | DSL Kotlin type-safe para construir árvores de UI no backend. Contém Builders para Tiles, Events, Screens e Graphs. |
| `mosaic-ksp` | Processador KSP (JVM) que lê `@Triggers`/`@ItemTrigger` nos schemas de um módulo e gera um `TriggerRegistry` (nome de wire do nó → tipo e triggers que dispara). `mosaic-core` o aplica a si mesmo e publica `BuiltInTriggerRegistry`; um host pode aplicá-lo ao módulo dos seus schemas. |
| `mosaic-client` | Engine de renderização de UI para apps cliente. Deserializa JSON em árvores `TileSchema` e renderiza como Composables. Executa lógica `EventSchema` via `EventRunner`s. |
| `mosaic-server-test` | Módulo JVM que o backend adiciona como `testImplementation`. Roda o `mosaic-client` real offscreen (compose ui-test no Desktop) contra o backend em memória (`ktorServer`/`lambdaServer`), com JSON real dos dois lados, tempo virtual e `DeviceProfile`/`NetworkProfile`/`DeviceResources` simulados; acha tiles pelo id (Regra 12), registra requests e a timeline de events, compara screenshots com goldens e valida telas sem client (`assertValid`). Skill: `skill/mosaic-server-test/`. |
| `mosaic-gradle-plugin` | Plugin Gradle (`dev.catbit.mosaic.pwa`), build incluído via `pluginManagement`. Opcional: transforma a distribuição Wasm de um app web em PWA (manifest, ícones, service worker com precache e COOP/COEP, `index.html` ajustado). Desligado por padrão. |
| `test-support` | Não publicado. O formato dos testes (`testCase`, `given`, `whenever`, `then`), usado pelos testes de todos os módulos. |
| `sample-server` | Implementação Ktor de referência. Mostra como servir telas SDUI usando `mosaic-server` — também é o showroom interativo do framework. |
| `sample-client` | App cliente de referência (Android, iOS, Desktop e Web). Bootstrap via `MosaicApplication(applicationId, baseUrl, ...)`. |

Todo componente segue **Schema** (`mosaic-core`, o contrato) → **Builder** (`mosaic-server`, a DSL) → **Definition, Holder, HolderBuilder e Renderer ou Runner** (`mosaic-client`).

## Regras

Os números são estáveis: specs, skills e código os citam.

1. **Leia uma implementação parecida antes de escrever código.** `TriggerEventEvent*` para events, `ButtonTile*` para tiles.
2. **Siga o padrão existente**, não invente arquitetura.
3. **Pacotes e tipos como os vizinhos:** `Definition`, `Runner` e `HolderBuilder` são `object`; `Holder` é `class`. Sem subpacote novo.
4. **Runner novo** nasce com `TODO("[Name]EventRunner not yet implemented")`, até haver instrução para implementar.
5. **Renderer novo** idem, com `TODO("[Name]TileRenderer not yet implemented")`.
6. **Cenário não óbvio: proponha e espere aprovação** antes de gerar código (builder aninhado, estado extra no holder, subtipo sealed, conflito de nome com o Compose, mudança num mecanismo existente).
7. **Registre todo schema no `MosaicSerializer`** e toda definition no `MosaicModules.kt`. Sem o registro, a desserialização falha em runtime.
8. **Mudou um Tile ou Event? Sincronize na mesma tarefa** KDoc, catálogo, skills, showroom e, para tiles, a matriz de paridade. Lista na skill `mosaic-component`.
9. **Sem comentário `//`**, salvo pedido ou um porquê que o código não mostra. KDoc de schema, builder e API pública é obrigatório e descreve só o comportamento real.
10. **Toda mudança atualiza tudo o que a menciona:** docs, skills, README, samples, scripts. Termine com um `grep` do valor antigo.
11. **Página do showroom é completa e vista funcionando** em 1440x900 e 390x844. Padrão em `docs/showroom.md`.
12. **Todo tile renderizado leva o próprio id como `testTag`**, logo antes de `styledWith`; item com id leva `itemTestTag(tileId, itemId)`, nunca montado à mão. Exceções (`ButtonGroup`, links do `RichText`) são documentadas no KDoc, no catálogo e na skill `mosaic-server-test`.
13. **Teste prova comportamento, em `given`/`whenever`/`then`, e foi visto falhando.** Regras em `docs/testing.md`; `make check` confere o formato.

## Conduta

- O mantenedor é o Rodrigo; responda em português do Brasil. Artefatos do OpenSpec, KDoc, catálogos e skills publicadas são em inglês.
- Push, bump de versão e archive de change só com pedido explícito.
- Bug do framework é reportado com evidência, nunca contornado em silêncio. Relate só o que viu rodar.
- Não procure em `~/.gradle/caches`: a API de uma lib se confere na documentação ou no uso existente.
- Pare só os processos que você subiu; não rode duas plataformas de teste ao mesmo tempo.
- Trabalho maior que uma correção é uma change do OpenSpec: `opsx:propose` → `opsx:apply` → `opsx:archive`.

## Comandos

```bash
make check                                   # docs e regras de teste, em segundos
make test                                    # todas as suítes, uma plataforma por vez
./gradlew :mosaic-client:jvmTest --tests '<FQN>'   # as outras plataformas: skill verify
MOSAIC_OPEN_BROWSER=false make dev-up        # servidor :5090 e web :5080, sem abrir o Chrome
make dev-down
./gradlew :sample-client:desktopApp:run      # client Desktop
./gradlew :sample-client:androidApp:installDebug -Pmosaic.environment=emulator
./gradlew :sample-client:webApp:wasmJsBrowserDistribution -Pmosaic.pwa=true
make publish-local                           # Maven local
```

Stack: Kotlin 2.x, Compose Multiplatform, Ktor, kotlinx.serialization, Koin, Coroutines, Room 3, Coil 3, Navigation 3. Android minSdk 26. Versões em `gradle/libs.versions.toml`.
