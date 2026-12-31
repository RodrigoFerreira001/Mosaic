# Showroom

O showroom é o `sample-server` renderizado pelo `sample-client`. Toda página de tile, event ou mecanismo tem documentação completa e verificada (Regra 11). Referência de qualidade: a página do `Button`; de rigor: `UpdateTiles`, `EvaluateData` e `Navigate` ("Every parameter in detail", `propertyGuide`).

## Conteúdo

- **Fonte:** schema, builder e runner/renderer lidos no código. O que não foi lido nem visto rodando não entra no texto.
- **Ordem da página:** Overview, Try it, In a real system, Examples and variations, Code, Properties, Schemas, Triggers fired, Good to know, Related. Sem "How it works".
- **Cada propriedade, subtipo e variante:** o que faz, valores aceitos, default, casos-limite (vazio, tipo errado, ausente, repetição, falha), um exemplo visual que funciona e o código que o produz. Tipo interno (`Expression`, `UpdateData`, `PopUpTo`…) tem o próprio card.
- **Três casos de uso compostos**, com fluxo real de sistema, e "use/avoid" com o motivo. Todo exemplo volta ao estado inicial e aguenta vazio, só espaços e repetição.
- **Texto e demo novos**, nunca reaproveitados de uma página antiga. Código só quando ensina algo.
- **Mecanismo:** o que é, quando importa, como funciona, exemplo de servidor e client, armadilhas confirmadas.

## Visual

- Precisa funcionar em 1440x900 e 390x844: sem largura fixa acima de 330 dp, `FlowRow` nas linhas de demo, tabelas viram cards em janela estreita, leitura em até ~1000 dp, coluna única.
- Cards da mesma linha com a mesma altura. Nada decorativo sem função, nem hero com contadores.
- Demo que depende de toque diz isso e oferece um caminho com mouse.
- Mudança em `ShowroomDocs.kt`, `ShowroomComponents.kt` ou `ShowroomHub.kt` afeta todas as páginas: confira várias.

## Onde fica

Página de tile em `sample-server/.../screens/tile_details/builders/`, de event em `.../event_details/builders/`, registrada no manager correspondente e com card em `TilesScreenBuilder.kt` ou `EventsScreenBuilder.kt`; editorial em `.../showroom/editorial/`. As tabelas de propriedades ficam em `ShowroomCatalogDataTiles.kt` e `ShowroomCatalogDataEvents.kt`, editadas à mão junto com o catálogo.

Para verificar no browser, use a skill `verify` (`.claude/skills/verify/SKILL.md`).
