package dev.catbit.mosaic.sample.server.testing_guide

import dev.catbit.mosaic.sample.core.schemas.tiles.code.CodeViewerTileSchema
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GRADLE_SETUP_KTS
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.GRADLE_SETUP_TOML
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingPages
import dev.catbit.mosaic.sample.server.endpoints.screen.screens.testing.testingSnippets
import dev.catbit.mosaic.test.testCase
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TestingGuideSnippetsSyncTest {

    private val sources = File("src/test/kotlin/dev/catbit/mosaic/sample/server/testing_guide")
    private val moduleSources = listOf(File("../mosaic-server-test/src/test/kotlin/dev/catbit/mosaic/server/test/snippets/CustomComponentsSnippetsTest.kt"))
    private val region = Regex(
        """^[ \t]*// region (\S+)[ \t]*\n(.*?)^[ \t]*// endregion[ \t]*$""",
        setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.MULTILINE)
    )

    private fun regions(): Map<String, String> = (sources.listFiles { file -> file.extension == "kt" }.orEmpty().sortedBy { it.name } + moduleSources)
        .flatMap { file -> region.findAll(file.readText()).map { it.groupValues[1] to it.groupValues[2].trimIndent() }.toList() }
        .toMap()

    private fun pageBlocks(): List<Pair<String, String>> = testingPages.flatMap { page ->
        page.sections.flatMap { section ->
            section.variants.map { page.title to it.code } +
                section.examples.filter { it.language == CodeViewerTileSchema.Language.KOTLIN }.map { page.title to it.code }
        }
    }

    @Test
    fun `the generated snippets are the regions of the testing guide tests`() = testCase {
        val fresh = given { regions() }

        val stale = whenever { (fresh.keys + testingSnippets.keys).filter { fresh[it] != testingSnippets[it] } }

        then { assertEquals(emptyList(), stale, "Snippets out of date. Run sample-server/tools/generate_testing_snippets.py") }
    }

    @Test
    fun `every Kotlin block on a Testing page is a compiled snippet`() = testCase {
        val snippets = given { testingSnippets.values.toSet() }

        val notCompiled = whenever { pageBlocks().filter { (_, code) -> code != GRADLE_SETUP_KTS && code !in snippets } }

        then { assertEquals(emptyList(), notCompiled.map { (page, code) -> "$page: ${code.lineSequence().first()}" }) }
    }

    @Test
    fun `every snippet is shown on a Testing page`() = testCase {
        val shown = given { pageBlocks().map { it.second }.toSet() }

        val unused = whenever { testingSnippets.filterValues { it !in shown }.keys }

        then { assertEquals(emptySet(), unused) }
    }

    @Test
    fun `the setup blocks are the ones the README documents`() {
        val readme = File("../README.md").readText()
        assertTrue(GRADLE_SETUP_TOML in readme, "The TOML setup block on the Overview page differs from README.md")
        assertTrue(GRADLE_SETUP_KTS in readme, "The Gradle setup block on the Overview page differs from README.md")
    }
}
