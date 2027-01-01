---
name: verify
description: Use before saying any change in this repository is done, and whenever asked to test, run the suites, check the showroom in a browser or verify a fix. How to run each module's tests on JVM, Android, iOS and Wasm without freezing the Mac, how to read the results, and how to check a demo with Playwright.
---

# Verificar uma mudança

Mostre evidência: o comando e o resultado. O que não rodou é dito como não rodado.

## 1. Conferências rápidas

`make check` roda `scripts/check_docs.py` (links, tamanhos, catálogo completo) e `scripts/check_tests.py` (regras de `docs/testing.md` que dá para conferir por máquina, entre elas o formato `given`/`whenever`/`then` e os imports não usados).

## 2. Testes

| O que mudou | Rode |
|---|---|
| `mosaic-core` | `:mosaic-core:jvmTest`; mudança de schema também `:mosaic-server:test :sample-server:test` |
| `mosaic-server` | `:mosaic-server:test :sample-server:test` |
| `mosaic-client` | `:mosaic-client:jvmTest --tests '<FQN>'`, depois as outras plataformas |
| `mosaic-server-test` | `:mosaic-server-test:test` e `:mosaic-server-test:recordEnvironmentTest` |
| `mosaic-ksp` / plugin | `:mosaic-ksp:test` / `./gradlew -p mosaic-gradle-plugin test` |
| `sample-server` | `:sample-server:test` |

| Plataforma do client | Tarefa | Filtro |
|---|---|---|
| JVM | `jvmTest` | `--tests '<FQN>'` |
| Android (Robolectric) | `testAndroidHostTest` | `--tests '<FQN>'` |
| iOS (simulador) | `iosSimulatorArm64Test` | `--tests '*<Classe>*'` |
| Wasm (Chrome headless) | `wasmJsBrowserTest` | `--tests '*.<Classe>.*'`; a suíte inteira: `make test-wasm` |
| Android (emulador) | `connectedAndroidDeviceTest` | `-Pandroid.testInstrumentationRunnerArguments.class=<FQN>` |

- O emulador é o AVD `mosaic_test` (Android 16, câmera emulada): `~/Library/Android/sdk/emulator/emulator -avd mosaic_test -no-window -no-audio -no-snapshot-save`. Resultado em `mosaic-client/build/outputs/androidTest-results/`. Ao fim, `adb emu kill`, só se foi você que o abriu.
- Uma plataforma por vez, com `caffeinate -is` e heap menor: `./gradlew <tarefa> -Dorg.gradle.jvmargs=-Xmx4g --max-workers=2`.
- Resultado: os XMLs em `<módulo>/build/test-results/<tarefa>/`. Saída vazia não prova que passou.
- Teste novo: veja-o falhar contra código quebrado de propósito e restaure o código.
- Cobertura: `./gradlew koverVerify` confere os mínimos; `make coverage` gera os relatórios.
- Tudo: `make test`, ou `make test-jvm`, `make test-ios` e `make test-wasm` (cerca de 35 min).
- Ao fim, `./gradlew --stop`; pare só o que você subiu.

## 3. Showroom no browser

1. `MOSAIC_OPEN_BROWSER=false make dev-up` (servidor :5090, web :5080, logs em `build/dev-logs/`). Sem a variável, abre uma aba no Chrome do mantenedor. Mudou o servidor? Reinicie com `make dev-down`; o client recompila sozinho.
2. Use Playwright, com o pacote npm fora do repositório e o Chromium do cache. A UI é um canvas: navegue por URL (`http://localhost:5080/#tiles/Button`), coordenadas e screenshots.
3. Veja em 1440x900 e 390x844: caso feliz, vazio, repetição e reset. Em animação, tire vários quadros.
4. `make dev-down`.

Armadilhas conhecidas: `docs/pitfalls.md`.
