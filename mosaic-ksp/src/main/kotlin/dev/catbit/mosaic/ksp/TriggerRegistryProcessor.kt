package dev.catbit.mosaic.ksp

import com.google.devtools.ksp.getAllSuperTypes
import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.processing.SymbolProcessorEnvironment
import com.google.devtools.ksp.processing.SymbolProcessorProvider
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSAnnotation
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.symbol.KSTypeAlias
import com.squareup.kotlinpoet.ClassName
import com.squareup.kotlinpoet.CodeBlock
import com.squareup.kotlinpoet.FileSpec
import com.squareup.kotlinpoet.TypeSpec
import com.squareup.kotlinpoet.ksp.writeTo

private const val TRIGGERS = "dev.catbit.mosaic.core.annotations.Triggers"
private const val ITEM_TRIGGER = "dev.catbit.mosaic.core.annotations.ItemTrigger"
private const val SERIAL_NAME = "kotlinx.serialization.SerialName"
private const val TILE_SCHEMA = "dev.catbit.mosaic.core.data.schemas.tile.TileSchema"
private const val EVENT_SCHEMA = "dev.catbit.mosaic.core.data.schemas.event.EventSchema"

private const val RUNTIME_PACKAGE = "dev.catbit.mosaic.core.triggers"
private const val PACKAGE_OPTION = "mosaic.triggers.package"
private const val NAME_OPTION = "mosaic.triggers.name"
private const val DEFAULT_PACKAGE = "dev.catbit.mosaic.triggers.generated"
private const val DEFAULT_NAME = "GeneratedTriggerRegistry"

/** Creates the [TriggerRegistryProcessor] of a KSP run. */
class TriggerRegistryProcessorProvider : SymbolProcessorProvider {
    override fun create(environment: SymbolProcessorEnvironment): SymbolProcessor =
        TriggerRegistryProcessor(environment.codeGenerator, environment.logger, environment.options)
}

/**
 * Reads `@Triggers` and `@ItemTrigger` on the tile and event schemas of the module it runs on and generates one object, a `TriggerRegistry` keyed by wire name (the schema's `@SerialName`), with the kind of each node and its triggers by wire name in declaration order.
 * It refers to the annotations and to the base schema types by qualified name, so it does not depend on `mosaic-core`. A trigger is named by its own class: one named through a `typealias` fails the build. The object is named by the options `mosaic.triggers.package` and `mosaic.triggers.name`.
 */
class TriggerRegistryProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger,
    options: Map<String, String>,
) : SymbolProcessor {

    private class Node(val kind: String, val triggers: List<Pair<String, String?>>)

    private val packageName = options[PACKAGE_OPTION] ?: DEFAULT_PACKAGE
    private val objectName = options[NAME_OPTION] ?: DEFAULT_NAME
    private val nodes = sortedMapOf<String, Node>()
    private val sources = mutableSetOf<KSFile>()
    private var failed = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        resolver.getSymbolsWithAnnotation(TRIGGERS).forEach { symbol ->
            if (symbol is KSClassDeclaration) collect(symbol) else fail("@Triggers is only valid on a class", symbol)
        }
        return emptyList()
    }

    override fun finish() {
        if (failed || nodes.isEmpty()) return
        render().writeTo(codeGenerator, aggregating = true, originatingKSFiles = sources.toList())
    }

    private fun collect(declaration: KSClassDeclaration) {
        val name = declaration.qualifiedName?.asString().orEmpty()
        val wireName = declaration.serialName() ?: return fail("$name has @Triggers but no @SerialName", declaration)
        val kind = declaration.kind() ?: return fail("$name has @Triggers but is neither a tile nor an event schema", declaration)
        val annotation = declaration.annotations.first { it.qualifiedName() == TRIGGERS }
        val triggers = annotation.list("triggers").filterIsInstance<KSType>().map { type ->
            if (type.declaration is KSTypeAlias) return fail(aliasMessage(name, type), declaration)
            val triggerDeclaration = type.declaration as? KSClassDeclaration
            triggerDeclaration?.serialName() ?: return fail("$name declares the trigger ${type.declaration.qualifiedName?.asString()}, which has no @SerialName", declaration)
        }
        val items = annotation.list("itemTriggers").filterIsInstance<KSAnnotation>().associate { item ->
            val type = item.argument("trigger") as? KSType
            if (type?.declaration is KSTypeAlias) return fail(aliasMessage(name, type), declaration)
            val trigger = type?.declaration?.let { it as? KSClassDeclaration }?.serialName()
            val list = item.argument("itemList") as? String
            if (trigger == null || list == null) return fail("$name has an @ItemTrigger that cannot be read", declaration)
            if (trigger !in triggers) return fail("$name has an @ItemTrigger for $trigger, which is not in its @Triggers list", declaration)
            trigger to list
        }
        if (nodes.containsKey(wireName)) return fail("$name repeats the wire name $wireName", declaration)
        nodes[wireName] = Node(kind, triggers.map { it to items[it] })
        declaration.containingFile?.let(sources::add)
    }

    private fun aliasMessage(name: String, type: KSType) =
        "$name names the trigger ${type.declaration.qualifiedName?.asString()} through a typealias; @Triggers takes the trigger class itself"

    private fun fail(message: String, symbol: KSAnnotated) {
        failed = true
        logger.error(message, symbol)
    }

    private fun KSClassDeclaration.serialName(): String? =
        annotations.firstOrNull { it.qualifiedName() == SERIAL_NAME }?.argument("value") as? String

    private fun KSClassDeclaration.kind(): String? {
        val supers = getAllSuperTypes().mapNotNull { it.declaration.qualifiedName?.asString() }.toSet()
        return when {
            TILE_SCHEMA in supers -> "TILE"
            EVENT_SCHEMA in supers -> "EVENT"
            else -> null
        }
    }

    private fun KSAnnotation.qualifiedName(): String? = annotationType.resolve().declaration.qualifiedName?.asString()

    private fun KSAnnotation.argument(name: String): Any? = arguments.firstOrNull { it.name?.asString() == name }?.value

    private fun KSAnnotation.list(name: String): List<*> = argument(name) as? List<*> ?: emptyList<Any>()

    private fun render(): FileSpec {
        val registry = ClassName(RUNTIME_PACKAGE, "TriggerRegistry")
        val nodeTriggers = ClassName(RUNTIME_PACKAGE, "NodeTriggers")
        val nodeKind = ClassName(RUNTIME_PACKAGE, "NodeKind")
        val firedTrigger = ClassName(RUNTIME_PACKAGE, "FiredTrigger")
        val map = CodeBlock.builder().add("mapOf(\n").indent()
        nodes.forEach { (wireName, node) ->
            map.add("%S·to·%T(\n", wireName, nodeTriggers).indent()
            map.add("%T.%L,\n", nodeKind, node.kind)
            if (node.triggers.isEmpty()) {
                map.add("emptyList(),\n")
            } else {
                map.add("listOf(\n").indent()
                node.triggers.forEach { (trigger, itemList) ->
                    if (itemList == null) map.add("%T(%S),\n", firedTrigger, trigger) else map.add("%T(%S,·%S),\n", firedTrigger, trigger, itemList)
                }
                map.unindent().add("),\n")
            }
            map.unindent().add("),\n")
        }
        map.unindent().add(")")
        val type = TypeSpec.objectBuilder(objectName)
            .superclass(registry)
            .addSuperclassConstructorParameter(map.build())
            .addKdoc("Generated by `mosaic-ksp` from the `@Triggers` annotations of the schemas of this module. Do not edit.")
            .build()
        return FileSpec.builder(packageName, objectName).addType(type).build()
    }
}
