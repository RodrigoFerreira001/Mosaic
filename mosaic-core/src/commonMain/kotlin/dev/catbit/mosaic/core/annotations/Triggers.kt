package dev.catbit.mosaic.core.annotations

import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
import kotlin.reflect.KClass

/**
 * Declares, right on a [dev.catbit.mosaic.core.data.schemas.tile.TileSchema]/
 * [dev.catbit.mosaic.core.data.schemas.event.EventSchema] class itself, which [EventTrigger]s it can
 * fire — living documentation visible to a human (or another LLM) reading the schema's source,
 * without them having to also read its `TileRenderer`/`EventRunner` implementation in `mosaic-client`
 * to find out, and machine-readable metadata: the `mosaic-ksp` processor reads it and generates a
 * [dev.catbit.mosaic.core.triggers.TriggerRegistry] (`BuiltInTriggerRegistry` for the built-in schemas)
 * that every target of `mosaic-core` can read, so a backend or a tool never has to copy this list by hand.
 * `AnnotationRetention.BINARY` keeps the annotation in the compiled class, so a processor can also read
 * the schemas of a library a host depends on. Every built-in tile/event declares it, and a custom one
 * must too; a schema that fires nothing declares `@Triggers([])`, so a missing annotation always means a
 * forgotten one. Each trigger is named by its own class: `mosaic-ksp` fails the build for one named
 * through a `typealias`.
 *
 * @property triggers every [EventTrigger] subtype the annotated schema can fire, in the order they are
 *   documented.
 * @property itemTriggers the triggers of [triggers] that carry the id of an item of the schema's own
 *   list (`OnMenuItemClick(itemId)`), each with the serial name of that list.
 */
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.BINARY)
annotation class Triggers(
    val triggers: Array<KClass<out EventTrigger>>,
    val itemTriggers: Array<ItemTrigger> = [],
)

/**
 * Says that [trigger], one of the triggers a schema declares in [Triggers], carries the id of an item
 * and which list of the same schema holds the items: `@ItemTrigger(OnMenuItemClickEventTrigger::class,
 * "items")` on `MenuTileSchema`. Used only inside [Triggers.itemTriggers].
 *
 * @property trigger the trigger that names an item.
 * @property itemList the `@SerialName` of the schema's list of items.
 */
@Retention(AnnotationRetention.BINARY)
annotation class ItemTrigger(
    val trigger: KClass<out EventTrigger>,
    val itemList: String,
)
