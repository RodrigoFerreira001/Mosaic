### `EventRunningScope` — API rápida

```kotlin
incomingData: Any?                              // dado que chegou do evento anterior
onTrigger(EventTriggers.onSuccess(), data = x) // dispara eventos filhos com o trigger dado
runEventInline(eventSchema, data = x)          // executa um EventSchema arbitrário imediatamente
runEventsInline(eventSchemas, data = x)        // idem, para uma lista
broadcastData(data)                             // envia BroadcastData para os tiles da screen
// runEvent já é suspend — para IO, envolva o corpo em withContext(Dispatchers.IO) { }, sem wrapper especial
get<SomeUseCase>()                             // injeção via Koin (também getOrNull / getAll)
incomingData.asMapAny()                        // cast para Map<String, AnySerializable>?
incomingData.asMapString()                     // cast para Map<String, String>?
logError(throwable = t, tag = "...")           // loga erro via MosaicLogger
log(level, msg)                                // log genérico

// Propriedades para manipular a screen:
tilesEditor / tilesEventDispatcher / tilesOverlaysEditor / tilesValueProducer
screenDataHolder / screenBehaviorsHolder
```

### `TileRenderingScope` — API rápida

```kotlin
triggerEvent(EventTriggers.onClick(), data = x) // dispara os events do tile com o trigger dado
dispatchEvent(tileEvent)                        // TileEvent direcionado a este tile
dispatchGroupEvent(tileGroupEvent)              // TileGroupEvent para um grupo
RenderChild(tileSchema)                         // renderiza um filho
RenderChildren(tileSchemas)                     // renderiza lista de filhos
```

### Tipos concretos de `AnySerializable` em runtime

`AnySerializable` é `typealias` para `Any`. Após deserialização do JSON:

| JSON | Tipo Kotlin |
|------|-------------|
| `"string"` | `String` |
| `true` / `false` | `Boolean` |
| número inteiro | `Int` ou `Long` |
| número decimal | `Double` |
| `[...]` | `List<Any?>` |
| `{...}` | `Map<String, Any?>` |
| `null` | `null` |
