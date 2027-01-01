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
| Instrumentado | O que só o sistema real mostra: permissões, câmera, seletores, downloads, insets do sistema | Emulador `mosaic_test`; poucos, um por fluxo do sistema |

Os testes instrumentados ficam em `mosaic-client/src/androidDeviceTest`, em inglês e num celular inteiro: `deviceTest` abre um `MosaicApplication` com um botão que dispara o evento, servido por um servidor HTTP no próprio aparelho, e o UiAutomator mexe no sistema. Como rodar: skill `verify`.

O que duas ou mais plataformas fazem igual é um contrato em `commonTest` (`KtorUploadContract`, `StorageBackendContract`…), que o teste de cada plataforma estende.

O Robolectric basta para comportamento de UI. Um caso só sobe para o emulador quando depende da UI do sistema ou de algo que o Robolectric não implementa.

## Regras

**T1. Comportamento, não implementação.** O teste entra pela API pública e afirma o que sai: nó renderizado, evento disparado com seu dado, estado, request enviado, dado gravado, erro logado. Uma reescrita interna que mantém o contrato não pode quebrá-lo.

**T2. Colaboradores reais.** `EventManager`, holders, `MosaicSerializer`, grafo Koin e banco são os de verdade. Só a fronteira do processo é trocada, por um fake: rede (`FakeServer`, `MockEngine`), relógio, seletores do sistema. Biblioteca de mock não entra no projeto.

**T3. Um comportamento por teste**, no formato da T14. Vários asserts valem quando descrevem o mesmo resultado. Se o nome precisa de "e" para ligar dois comportamentos, são dois testes.

**T4. O nome diz a condição e o resultado:** `aDisabledButtonIgnoresTaps`, não `testClick`. Nome entre crases só em source set JVM.

**T5. Legível sem sair do teste.** Os valores que importam para o caso estão no corpo. Fábricas (`button(enabled = false)`) têm defaults válidos e o teste passa só o que muda. Um helper que verifica tem no nome o que verifica.

**T6. Sem lógica no corpo.** Nada de `if`, `when` ou `try` decidindo o que verificar. Uma tabela de casos usa `forEachCase`: a mesma ação e o mesmo assert para cada linha, e uma linha que se lê na falha (não uma lambda, que imprime um endereço). Se linhas da tabela pedem asserts diferentes, são dois testes. O esperado é escrito por extenso, nunca calculado como o código de produção calcula.

**T7. Asserção exata.** Afirme o valor. `assertNotNull`, `assertTrue(x.isNotEmpty())` e "não lançou" não bastam quando dá para afirmar o conteúdo; para cor desenhada, `assertEquals(setOf(red), shown.colorsAmong(setOf(red, blue)))`. Ausência se prova junto com a presença: primeiro o caso em que aparece.

**T8. Isolado e determinístico.** Cada teste cria o próprio estado. Tempo virtual (`runTest`, `mainClock`, `VirtualClock`); nada de `sleep`, `delay` real, relógio, fuso ou locale da máquina. Não depende de ordem. Quem testa o próprio relógio entra em `CLOCK_IS_THE_SUBJECT`, no `check_tests.py`.

**T9. Visto falhando.** Antes de aceitar, quebre a linha de produção que ele protege (inverta o operador, apague a condição, troque o retorno) e veja-o falhar pelo motivo certo.

**T10. Nada em produção só para teste:** nenhum método, flag ou visibilidade. Falta uma costura? Proponha ao mantenedor.

**T11. Nas quatro plataformas.** O que não precisa de ferramenta da JVM fica em `commonTest`; UI comum estende `PlatformUiTest`, com um único teste do Compose devolvido pela função: no Wasm, o que não é devolvido nunca é esperado e passa sem verificar nada.

**T12. Intermitente é defeito.** Ache a causa; não repita até passar, nem aumente timeout para esconder.

**T13. Bug achado é corrigido** na mesma tarefa, com o teste que falhou por causa dele, e relatado no fim. Pergunte antes só se a correção muda um mecanismo existente ou a API pública. Defeito de uma biblioteca é reportado com evidência. O teste nunca é afrouxado para passar.

**T14. Todo teste é escrito em `given`, `whenever` e `then`.** Veja [O formato](#o-formato). Só ficam fora os testes que são o exemplo de um guia para quem usa o Mosaic (`snippets/` e `*Snippets*Test.kt`), escritos com a API pública.

**T15. Sem import que não se usa.**

## O formato

As fases vêm do módulo `test-support` (`dev.catbit.mosaic.test`), que não é publicado. Cada uma devolve o seu valor à seguinte, e `testCase` falha se faltar `whenever` ou `then`.

```kotlin
@Test
fun aDisabledButtonIgnoresTaps() = tileScreenTest {
    given { show(button(enabled = false)) }

    whenever { node().performClick() }

    then { assertEquals(emptyList(), harness.ran) }
}
```

| Fase | O que vai nela |
|---|---|
| `given` | De onde o caso parte. Opcional, pode repetir. Um assert aqui só garante o ponto de partida (o tile está visível antes de sumir) |
| `whenever` | A única ação testada: a chamada, o gesto, o `show` de um tile cujo visual se confere. Nunca só um dado, uma leitura ou o esperado. Sem assert |
| `then` | Só verifica. Não renderiza, não toca e não provoca erro: a referência de uma comparação ("igual ao tile simples") é desenhada no `given` |

- **Vários casos da mesma ação:** `forEachCase(tabela) { (entrada, esperado) -> ... }`, cada linha com as suas fases. A falha já diz a linha, então não repita o caso na mensagem.
- **Passos que partem um do outro, ou uma verificação compartilhada chamada mais de uma vez:** `case("o nome") { ... }`. Se nada é compartilhado, prefira testes separados.
- **Um erro esperado:** `val failure = whenever { failureOf { ... } }` e `assertIs<Tipo>(failure)` no `then`.
- **Conteúdo de milhares de bytes:** `assertSameBytes(esperado, obtido)`, que diz os tamanhos e a primeira diferença. O `assertContentEquals` imprime tudo e, no browser, uma mensagem acima de 1 MB faz o Gradle perder os resultados da classe.
- **Verificação compartilhada:** uma extensão de `TestCase<...>` com as fases dentro (`followsTheBaseContract`); o teste pode ser só a chamada.

O corpo de entrada depende do que o teste precisa:

| Entrada | Quando |
|---|---|
| `testCase { }` | Código comum |
| `coroutineTestCase { }` | Função `suspend`, com tempo virtual |
| `composeTestCase { }` | Um `ComposeUiTest` cru |
| `tileScreenTest { }`, `eventTest { }` | Um tile ou um event de verdade |
| `mosaicTestCase(server) { }` | Backend e client, nos testes do `mosaic-server-test` e do sample |

## O que cada componente cobre

- **Schema:** ida e volta com todo campo fora do default, defaults de um payload mínimo, nomes de wire (`<Schema>ContractTest`).
- **Builder:** todo parâmetro no seu campo; só os obrigatórios, conferindo os defaults.
- **Event** (`<Nome>EventTest`): cada parâmetro, caso-limite documentado e trigger disparado com seu dado, inclusive a falha.
- **Tile** (`<Nome>TileTest`): cada parâmetro, default, estado (desabilitado, selecionado, carregando), gesto e seu trigger, `UpdateTiles`, test tags (Regra 12) e o contrato base (`followsTheBaseContract`).

O `CompletenessTest` do `mosaic-client` falha se a classe não existe; não confere que ela é boa. O `DeclaredTilesTest` e o `DeclaredEventsTest` passam por todo schema registrado e conferem que nada do que ele declara se perde quando um event dele muda.

Prefira **uma tabela de casos** a testes copiados; **propriedades** (ida e volta, idempotência, invariantes) para parser, serializer e conversão; **golden** só para o que é visual e grande, com poucos arquivos.

## Cobertura

Consequência, não objetivo: linha em 100% e branch travado por módulo (motivos em [`decisions.md`](decisions.md)). Não se escreve teste para alcançar uma linha. Se uma linha só é alcançada por um teste artificial, ela provavelmente está sobrando. `make coverage` gera os relatórios; `koverVerify` confere os mínimos.

## Todas as suítes

`make test` roda tudo, uma plataforma por vez; `make test-jvm` (Desktop, Android e cobertura), `make test-ios` e `make test-wasm` rodam uma parte. O `.github/workflows/tests.yml` roda o mesmo em todo pull request para a `main`.

## Suporte pronto

O formato: `test-support/`. O client, em `mosaic-client/src/commonTest/.../client/test/support/`: `tileScreenTest` e `TileScreen` (tela real; `looks` captura), `InteractionChecks`, `ColorChecks`, `EventHarness`, `eventTest` e `withEventHarness` (as fases num outro escopo), `composeTestCase`, `FakeServer`, `TransferServer`, `withTestStorage` (banco real), `mosaicTestKoin`, `TestScreen`, `ScriptedEvent`. Leia o que existe antes de criar outro.

Como rodar: skill `verify`. Armadilhas de Compose, Robolectric, iOS e Wasm: [`pitfalls.md`](pitfalls.md).

## Fontes

[Software Engineering at Google, cap. 12](https://abseil.io/resources/swe-book/html/ch12.html) e [13](https://abseil.io/resources/swe-book/html/ch13.html), [Fowler, UnitTest](https://martinfowler.com/bliki/UnitTest.html), [estratégia de testes do Android](https://developer.android.com/training/testing/fundamentals/strategies), [Robolectric](https://developer.android.com/training/testing/local-tests/robolectric), [Compose Multiplatform](https://kotlinlang.org/docs/multiplatform/compose-test.html).
