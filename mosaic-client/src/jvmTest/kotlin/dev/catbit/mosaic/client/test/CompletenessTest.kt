package dev.catbit.mosaic.client.test

import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class CompletenessTest {

    private val enforced = false

    private val repository = File("..").canonicalFile

    private val frameworkModules = listOf("mosaic-core", "mosaic-ksp", "mosaic-server", "mosaic-client", "mosaic-server-test")

    private val platformTestSourceSets = mapOf(
        "jvmMain" to "jvmTest",
        "androidMain" to "androidHostTest",
        "iosMain" to "iosTest",
        "wasmJsMain" to "wasmJsTest",
    )

    private val testFiles: List<File> by lazy {
        frameworkModules.flatMap { module ->
            File(repository, "$module/src").listFiles().orEmpty()
                .filter { it.isDirectory && it.name.endsWith("Test", ignoreCase = true) || it.name == "test" }
                .flatMap { sourceSet -> sourceSet.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList() }
        }
    }

    private val testClassNames: Set<String> by lazy {
        testFiles.flatMap { file -> Regex("""\bclass\s+(\w+)""").findAll(file.readText()).map { it.groupValues[1] }.toList() }.toSet()
    }

    private val testSources: String by lazy { testFiles.joinToString("\n") { it.readText() } }

    @Test
    fun theRepositoryIsFound() = testCase {
        val settings = whenever { File(repository, "settings.gradle.kts") }

        then { assertTrue(settings.isFile, "Expected the repository root at $repository") }
    }

    @Test
    fun everyTileHasItsOwnTest() = testCase {
        val missing = whenever { MosaicSerializer.defaultTileSerializers.keys.map { it.simpleName!!.removeSuffix("Schema") + "Test" }.filterNot { it in testClassNames } }

        then { report("tiles without their own test", missing) }
    }

    @Test
    fun everyEventHasItsOwnTest() = testCase {
        val missing = whenever { MosaicSerializer.defaultEventSerializers.keys.map { it.simpleName!!.removeSuffix("Schema") + "Test" }.filterNot { it in testClassNames } }

        then { report("events without their own test", missing) }
    }

    @Test
    fun everyTriggerIsUsedByATest() = testCase {
        val unused = whenever {
            MosaicSerializer.defaultEventTriggerSerializers.keys.map { it.simpleName!! }.filterNot { trigger ->
                val factory = trigger.removeSuffix("EventTrigger").replaceFirstChar { it.lowercase() }
                Regex("""\b$trigger\b|\b$factory\(""").containsMatchIn(testSources)
            }
        }

        then { report("triggers no test uses", unused) }
    }

    @Test
    fun everyPlatformFileWithAnActualHasATestOnItsPlatform() = testCase {
        val missing = whenever {
            listOf("mosaic-core", "mosaic-client").flatMap { module ->
                platformTestSourceSets.flatMap { (mainSourceSet, testSourceSet) ->
                    val testNames = File(repository, "$module/src/$testSourceSet").walkTopDown().filter { it.isFile }.map { it.name }.toSet()
                    File(repository, "$module/src/$mainSourceSet").walkTopDown()
                        .filter { it.isFile && it.extension == "kt" && Regex("""\bactual\b""").containsMatchIn(it.readText()) }
                        .map { it.name.substringBefore('.') + mainSourceSet.removeSuffix("Main").replaceFirstChar { c -> c.uppercase() } + "Test.kt" }
                        .filterNot { it in testNames }
                        .map { "$module/src/$testSourceSet/$it" }
                        .toList()
                }
            }
        }

        then { report("platform files with an actual and no test on their platform", missing) }
    }

    private fun report(title: String, missing: List<String>) {
        if (missing.isNotEmpty()) println("Completeness: ${missing.size} $title:\n" + missing.sorted().joinToString("\n") { "  $it" })
        if (enforced) assertTrue(missing.isEmpty(), "${missing.size} $title: ${missing.sorted()}")
    }
}
