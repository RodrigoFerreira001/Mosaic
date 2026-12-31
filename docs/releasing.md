# Versão e publicação

A versão só sobe com pedido explícito do mantenedor. Um bump muda, na mesma tarefa:

1. `mosaic` em `gradle/libs.versions.toml`.
2. Os seis exemplos de dependência do `README.md`.
3. Os snippets de "Adding Mosaic to your project" em `sample-server/.../get_started/GetStartedScreenBuilder.kt`.
4. As skills e os catálogos que citem a versão.

Módulo publicado novo entra também na lista de `.github/workflows/publish.yml`, no alvo `publish-local` do `Makefile`, no `settings.gradle.kts`, na tabela de módulos do `AGENTS.md`, no README, em `docs/architecture.md`, nas skills e num uso no sample.

Verificação: `grep` do valor antigo, sem resultado fora de `openspec/changes/archive/`.
