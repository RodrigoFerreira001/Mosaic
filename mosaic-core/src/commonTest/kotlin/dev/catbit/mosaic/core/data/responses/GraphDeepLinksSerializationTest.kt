package dev.catbit.mosaic.core.data.responses

import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.responses.graph.GraphResponse
import dev.catbit.mosaic.core.data.schemas.navigation.DeepLinkSchema
import dev.catbit.mosaic.core.data.schemas.navigation.RouteStep
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import dev.catbit.mosaic.test.testCase
import kotlinx.collections.immutable.persistentListOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GraphDeepLinksSerializationTest {

    private val json = MosaicSerializer().json

    private fun entry(deepLinks: List<DeepLinkSchema>) = GraphResponse.Entry(
        screenId = "tileDetails",
        initialTiles = persistentListOf(),
        initialEvents = persistentListOf(),
        failureTiles = persistentListOf(),
        failureEvents = persistentListOf(),
        deepLinks = deepLinks,
    )

    private fun graph(vararg entries: GraphResponse.Entry) =
        GraphResponse(entries = persistentListOf(*entries), startEntryId = "tileDetails")

    @Test
    fun `an entry without deep links has none`() = testCase {
        val result = whenever { entry(emptyList()).deepLinks.isEmpty() }

        then { assertTrue(result) }
    }

    @Test
    fun `deep links survive the wire`() = testCase {
        val links = given {
            listOf(
                DeepLinkSchema("tiles/{event}", listOf(RouteStep("home"), RouteStep("tileDetails", arguments = mapOf("k" to "v")))),
                DeepLinkSchema("home/events", listOf(RouteStep("home"), RouteStep("events", navigatorId = "home"))),
            )
        }

        val original = given { graph(entry(links)) }

        val decoded = whenever { json.decodeFromString(GraphResponse.serializer(), json.encodeToString(GraphResponse.serializer(), original)) }

        then { assertEquals(links, decoded.entries.single().deepLinks) }
    }

    @Test
    fun `an older payload without deep links decodes`() = testCase {
        val wire = given {
            """{"entries":[{"screenId":"a","initialTiles":[],"initialEvents":[],"failureTiles":[],"failureEvents":[]}],"startEntryId":"a"}"""
        }

        val decoded = whenever { json.decodeFromString(GraphResponse.serializer(), wire) }

        then { assertTrue(decoded.entries.single().deepLinks.isEmpty()) }
    }

    @Test
    fun `unknown fields on a route step are ignored and defaults apply`() = testCase {
        val wire = given {
            """{"entries":[{"screenId":"a","initialTiles":[],"initialEvents":[],"failureTiles":[],"failureEvents":[],
                "deepLinks":[{"pattern":"a/{x}","route":[{"screenId":"a","future":true}],"future":1}]}],"startEntryId":"a"}"""
        }

        val step = whenever { json.decodeFromString(GraphResponse.serializer(), wire).entries.single().deepLinks.single().route.single() }

        then {
            assertEquals(RouteStep("a"), step)
            assertEquals("root", step.navigatorId)
        }
    }

    @Test
    fun `the model keeps the deep links of the response`() = testCase {
        val links = given { listOf(DeepLinkSchema("tiles/{event}", listOf(RouteStep("tileDetails")))) }

        val model = whenever { GraphModel.fromGraphResponse(graph(entry(links))) }

        then {
            val result = model.entries.single().deepLinks
            assertEquals(links, result)
        }
    }
}
