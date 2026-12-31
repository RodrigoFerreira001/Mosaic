package dev.catbit.mosaic.ksp

import com.tschuchort.compiletesting.JvmCompilationResult
import com.tschuchort.compiletesting.KotlinCompilation
import com.tschuchort.compiletesting.SourceFile
import com.tschuchort.compiletesting.configureKsp
import com.tschuchort.compiletesting.sourcesGeneratedBySymbolProcessor
import dev.catbit.mosaic.core.triggers.FiredTrigger
import dev.catbit.mosaic.core.triggers.NodeKind
import dev.catbit.mosaic.core.triggers.NodeTriggers
import dev.catbit.mosaic.core.triggers.TriggerRegistry
import dev.catbit.mosaic.test.testCase
import org.jetbrains.kotlin.compiler.plugin.ExperimentalCompilerApi
import java.io.ByteArrayOutputStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCompilerApi::class)
class TriggerRegistryProcessorTest {

    private val imports = """
        package fixture

        import dev.catbit.mosaic.core.annotations.ItemTrigger
        import dev.catbit.mosaic.core.annotations.Triggers
        import dev.catbit.mosaic.core.data.schemas.event.EventSchema
        import dev.catbit.mosaic.core.data.schemas.event.trigger.EventTrigger
        import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnClickEventTrigger
        import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnDisplayEventTrigger
        import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnFailureEventTrigger
        import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnMenuItemClickEventTrigger
        import dev.catbit.mosaic.core.data.schemas.event.trigger.triggers.OnSuccessEventTrigger
        import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
        import kotlinx.serialization.SerialName
    """.trimIndent()

    private fun compile(body: String, options: Map<String, String> = emptyMap()): JvmCompilationResult =
        KotlinCompilation().apply {
            sources = listOf(SourceFile.kotlin("Fixture.kt", "$imports\n\n${body.trimIndent()}"))
            inheritClassPath = true
            messageOutputStream = ByteArrayOutputStream()
            configureKsp {
                symbolProcessorProviders += TriggerRegistryProcessorProvider()
                processorOptions += options
            }
        }.compile()

    private fun JvmCompilationResult.registry(name: String): TriggerRegistry =
        classLoader.loadClass(name).getField("INSTANCE").get(null) as TriggerRegistry

    private fun JvmCompilationResult.assertRefusedWith(message: String) {
        assertEquals(KotlinCompilation.ExitCode.COMPILATION_ERROR, exitCode, messages)
        assertTrue(message in messages, messages)
        assertEquals(emptyList(), sourcesGeneratedBySymbolProcessor.toList())
    }

    private val options = mapOf("mosaic.triggers.package" to "fixture.registry", "mosaic.triggers.name" to "FixtureRegistry")

    @Test
    fun theRegistryHasEveryAnnotatedTileAndEventByWireNameWithTriggersInDeclarationOrder() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnDisplayEventTrigger::class, OnClickEventTrigger::class])
                @SerialName("Card")
                abstract class CardTile : TileSchema

                @Triggers(
                    [OnClickEventTrigger::class, OnMenuItemClickEventTrigger::class],
                    itemTriggers = [ItemTrigger(OnMenuItemClickEventTrigger::class, itemList = "items")]
                )
                @SerialName("Menu")
                abstract class MenuTile : TileSchema

                @Triggers([OnSuccessEventTrigger::class, OnFailureEventTrigger::class])
                @SerialName("Fetch")
                abstract class FetchEvent : EventSchema

                @Triggers([])
                @SerialName("Quiet")
                abstract class QuietTile : TileSchema

                @SerialName("Unannotated")
                abstract class UnannotatedTile : TileSchema
                """,
                options
            )
        }

        then {
            assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
            val registry = result.registry("fixture.registry.FixtureRegistry")
            assertEquals(
                mapOf(
                    "Card" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnDisplay"), FiredTrigger("OnClick"))),
                    "Fetch" to NodeTriggers(NodeKind.EVENT, listOf(FiredTrigger("OnSuccess"), FiredTrigger("OnFailure"))),
                    "Menu" to NodeTriggers(NodeKind.TILE, listOf(FiredTrigger("OnClick"), FiredTrigger("OnMenuItemClick", "items"))),
                    "Quiet" to NodeTriggers(NodeKind.TILE, emptyList()),
                ),
                registry.nodes
            )
            assertEquals(listOf("Card", "Fetch", "Menu", "Quiet"), registry.nodes.keys.toList())
        }
    }

    @Test
    fun withoutOptionsTheRegistryGetsTheDefaultPackageAndName() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnClickEventTrigger::class])
                @SerialName("Chip")
                abstract class ChipTile : TileSchema
                """
            )
        }

        then {
            assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
            assertEquals(setOf("Chip"), result.registry("dev.catbit.mosaic.triggers.generated.GeneratedTriggerRegistry").nodes.keys)
        }
    }

    @Test
    fun aModuleWithoutAnnotatedSchemasGetsNoRegistry() = testCase {
        val result = whenever {
            compile(
                """
                @SerialName("Plain")
                abstract class PlainTile : TileSchema
                """,
                options
            )
        }

        then {
            assertEquals(KotlinCompilation.ExitCode.OK, result.exitCode, result.messages)
            assertEquals(emptyList(), result.sourcesGeneratedBySymbolProcessor.toList())
        }
    }

    @Test
    fun aSchemaWithoutSerialNameFails() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnClickEventTrigger::class])
                abstract class NamelessTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.NamelessTile has @Triggers but no @SerialName") }
    }

    @Test
    fun aClassThatIsNeitherATileNorAnEventFails() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnClickEventTrigger::class])
                @SerialName("Stray")
                abstract class Stray
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.Stray has @Triggers but is neither a tile nor an event schema") }
    }

    @Test
    fun aTriggerWithoutSerialNameFails() = testCase {
        val result = whenever {
            compile(
                """
                object NamelessTrigger : EventTrigger

                @Triggers([NamelessTrigger::class])
                @SerialName("Odd")
                abstract class OddTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.OddTile declares the trigger fixture.NamelessTrigger, which has no @SerialName") }
    }

    @Test
    fun anItemTriggerWhoseTriggerHasNoSerialNameFails() = testCase {
        val result = whenever {
            compile(
                """
                object NamelessTrigger : EventTrigger

                @Triggers([OnClickEventTrigger::class], itemTriggers = [ItemTrigger(NamelessTrigger::class, itemList = "items")])
                @SerialName("Odd")
                abstract class OddTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.OddTile has an @ItemTrigger that cannot be read") }
    }

    @Test
    fun anItemTriggerOutsideTheTriggersListFails() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnClickEventTrigger::class], itemTriggers = [ItemTrigger(OnMenuItemClickEventTrigger::class, itemList = "items")])
                @SerialName("Odd")
                abstract class OddTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.OddTile has an @ItemTrigger for OnMenuItemClick, which is not in its @Triggers list") }
    }

    @Test
    fun twoSchemasWithTheSameWireNameFail() = testCase {
        val result = whenever {
            compile(
                """
                @Triggers([OnClickEventTrigger::class])
                @SerialName("Twin")
                abstract class FirstTile : TileSchema

                @Triggers([OnClickEventTrigger::class])
                @SerialName("Twin")
                abstract class SecondTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("repeats the wire name Twin") }
    }

    @Test
    fun aTriggerNamedThroughATypealiasFails() = testCase {
        val result = whenever {
            compile(
                """
                typealias Click = OnClickEventTrigger

                @Triggers([Click::class])
                @SerialName("Aliased")
                abstract class AliasedTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.AliasedTile names the trigger fixture.Click through a typealias; @Triggers takes the trigger class itself") }
    }

    @Test
    fun anItemTriggerNamedThroughATypealiasFails() = testCase {
        val result = whenever {
            compile(
                """
                typealias ItemClick = OnMenuItemClickEventTrigger

                @Triggers([OnMenuItemClickEventTrigger::class], itemTriggers = [ItemTrigger(ItemClick::class, itemList = "items")])
                @SerialName("Aliased")
                abstract class AliasedTile : TileSchema
                """,
                options
            )
        }

        then { result.assertRefusedWith("fixture.AliasedTile names the trigger fixture.ItemClick through a typealias; @Triggers takes the trigger class itself") }
    }
}
