# Testes

Regras para escrever e revisar teste no Mosaic (Regra 13 do `AGENTS.md`). Escola clássica: testa-se comportamento observável, com colaboradores reais. `python3 scripts/check_tests.py` confere o que dá para conferir por máquina; o resto é revisão.

## Escolha o nível

Use o mais baixo que ainda prova o comportamento.

| Nível | O que prova | Onde |
|---|---|---|
| Unitário | Lógica pura, serialização, builders, holders, managers, parsing, estados | `commonTest` do módulo, ou `test` nos módulos JVM |
| Componente | Um tile ou event de verdade: `tileScreenTest`, `eventTest` | `mosaic-client/src/commonTest` |
| Plataforma | O `actual` de uma plataforma | `jvmTest`, `androidHostTest` (Robolectric), `iosTest`, `wasmJsTest`; arquivo `<base><Plataforma>Test.kt` |
| Fluxo | Backend e client juntos, com JSON real | `mosaic-server-test`, `sample-server/src/test` |
| Instrumentado | O que só o sistema real mostra: permissões, câmera, seletores, downloads, insets do sistema, WebView | Emulador `mosaic_test`; poucos, um por fluxo do sistema |

O Robolectric basta para comportamento de UI. Um caso só sobe para o emulador quando depende da UI do sistema ou de algo que o Robolectric não implementa.

## Regras

**T1. Comportamento, não implementação.** O teste entra pela API pública e afirma o que sai: nó renderizado, evento disparado com seu dado, estado, request enviado, dado gravado, erro logado. Uma reescrita interna que mantém o contrato não pode quebrá-lo.

**T2. Colaboradores reais.** `EventManager`, holders, `MosaicSerializer`, grafo Koin e banco são os de verdade. Só a fronteira do processo é trocada, por um fake: rede (`FakeServer`, `MockEngine`), relógio, seletores do sistema. Biblioteca de mock não entra no projeto.

**T3. Um comportamento por teste.** Preparar, agir, verificar, separados por linha em branco. Vários asserts valem quando descrevem o mesmo resultado. Se o nome precisa de "e" para ligar dois comportamentos, são dois testes.

**T4. O nome diz a condição e o resultado:** `aDisabledButtonIgnoresTaps`, não `testClick`. Nome entre crases só em source set JVM.

**T5. Legível sem sair do teste.** Os valores que importam para o caso estão no corpo. Fábricas (`button(enabled = false)`) têm defaults válidos e o teste passa só o que muda. Um helper que verifica tem no nome o que verifica.

**T6. Sem lógica no corpo.** Nada de `if`, `when` ou `try` decidindo o que verificar. Um laço só percorre uma tabela de casos: a mesma ação e o mesmo assert para cada linha, com o caso na mensagem. O esperado é escrito por extenso, nunca calculado como o código de produção calcula.

**T7. Asserção exata.** Afirme o valor. `assertNotNull`, `assertTrue(x.isNotEmpty())` e "não lançou" não bastam quando dá para afirmar o conteúdo. Ausência se prova junto com a presença: primeiro o caso em que aparece.

**T8. Isolado e determinístico.** Cada teste cria o próprio estado. Tempo virtual (`runTest`, `mainClock`, `VirtualClock`); nada de `sleep`, `delay` real, relógio, fuso ou locale da máquina. Não depende de ordem.

**T9. Visto falhando.** Antes de aceitar, quebre a linha de produção que ele protege (inverta o operador, apague a condição, troque o retorno) e veja-o falhar pelo motivo certo.

**T10. Nada em produção só para teste:** nenhum método, flag ou visibilidade. Falta uma costura? Proponha ao mantenedor.

**T11. Nas quatro plataformas.** O que não precisa de ferramenta da JVM fica em `commonTest`; UI comum estende `PlatformUiTest`, com um único `runComposeUiTest` devolvido pela função.

**T12. Intermitente é defeito.** Ache a causa; não repita até passar, nem aumente timeout para esconder.

**T13. Bug achado é reportado** com o teste que falha. O teste nunca é afrouxado para passar.

## O que cada componente cobre

- **Schema:** ida e volta com todo campo fora do default, defaults de um payload mínimo, nomes de wire (`<Schema>ContractTest`).
- **Builder:** todo parâmetro no seu campo; só os obrigatórios, conferindo os defaults.
- **Event** (`<Nome>EventTest`): cada parâmetro, caso-limite documentado e trigger disparado com seu dado, inclusive a falha.
- **Tile** (`<Nome>TileTest`): cada parâmetro, default, estado (desabilitado, selecionado, carregando), gesto e seu trigger, `UpdateTiles`, test tags (Regra 12) e o contrato base (`followsTheBaseContract`).

O `CompletenessTest` do `mosaic-client` confere que a classe existe; não confere que ela é boa.

Prefira **uma tabela de casos** a testes copiados; **propriedades** (ida e volta, idempotência, invariantes) para parser, serializer e conversão; **golden** só para o que é visual e grande, com poucos arquivos.

## Cobertura

Consequência, não objetivo: linha em 100% e branch travado por módulo (motivos em [`decisions.md`](decisions.md)). Não se escreve teste para alcançar uma linha. Se uma linha só é alcançada por um teste artificial, ela provavelmente está sobrando.

## Suporte pronto

Em `mosaic-client/src/commonTest/.../client/test/support/`: `tileScreenTest` e `TileScreen` (tela real; `looks` captura), `InteractionChecks`, `ColorChecks`, `EventHarness` e `eventTest`, `FakeServer`, `TransferServer`, `withTestStorage` (banco real), `mosaicTestKoin`, `TestScreen`, `ScriptedEvent`. Leia o que existe antes de criar outro.

Como rodar: skill `verify`. Armadilhas de Compose, Robolectric, iOS e Wasm: [`pitfalls.md`](pitfalls.md).

## Fontes

[Software Engineering at Google, cap. 12](https://abseil.io/resources/swe-book/html/ch12.html) e [13](https://abseil.io/resources/swe-book/html/ch13.html), [Fowler, UnitTest](https://martinfowler.com/bliki/UnitTest.html), [estratégia de testes do Android](https://developer.android.com/training/testing/fundamentals/strategies), [Robolectric](https://developer.android.com/training/testing/local-tests/robolectric), [Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-test.html).
