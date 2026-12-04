# mosaic-ksp

KSP processor that generates the trigger registry of a module's Mosaic schemas.

It reads `@Triggers` (and `@ItemTrigger`, inside it) on every tile and event schema of the module it runs on and writes one object, written with KotlinPoet, that extends `dev.catbit.mosaic.core.triggers.TriggerRegistry`: the schema's wire name (its `@SerialName`) to its `NodeKind` and its `FiredTrigger`s, in declaration order, each with the item list when it is an item trigger. `mosaic-core` applies it to itself and publishes `BuiltInTriggerRegistry`; a host applies it to the module that holds its own schemas and combines both with `+`.

## Options

| Option | Default | What it names |
|---|---|---|
| `mosaic.triggers.package` | `dev.catbit.mosaic.triggers.generated` | the package of the generated object |
| `mosaic.triggers.name` | `GeneratedTriggerRegistry` | the generated object |

## Build-time checks

The build fails, naming the class, when an annotated class has no `@SerialName`, is neither a `TileSchema` nor an `EventSchema`, repeats a wire name, declares a trigger without `@SerialName`, or has an `@ItemTrigger` that is not in its `@Triggers` list.

## Using it in a multiplatform module

```kotlin
plugins { alias(libs.plugins.ksp) }

ksp {
    arg("mosaic.triggers.package", "com.example.triggers")
    arg("mosaic.triggers.name", "AppTriggerRegistry")
}

dependencies {
    add("kspCommonMainMetadata", "dev.catbit:mosaic-ksp:<mosaic version>")
}

kotlin.sourceSets.commonMain {
    kotlin.srcDir(layout.buildDirectory.dir("generated/ksp/metadata/commonMain/kotlin"))
}

tasks.configureEach {
    val readsGenerated = name.startsWith("ksp") || name.startsWith("compile") && name.contains("Kotlin")
    if (name != "kspCommonMainKotlinMetadata" && readsGenerated) dependsOn("kspCommonMainKotlinMetadata")
}
```

`sample-core` is the reference: it applies the processor to its custom tile and trigger.
