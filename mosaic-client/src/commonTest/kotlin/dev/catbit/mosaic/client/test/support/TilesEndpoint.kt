package dev.catbit.mosaic.client.test.support

import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import dev.catbit.mosaic.core.data.schemas.network.TimeoutsSchema
import dev.catbit.mosaic.core.data.schemas.tile.TileSchema
import dev.catbit.mosaic.core.serialization.MosaicSerializer
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.headers
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.collections.immutable.persistentListOf
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.builtins.ListSerializer
import org.koin.dsl.module

/** The server of a screen whose tiles make requests of their own: put [module] in the screen, and answer through [server]. */
class TilesEndpoint {
    val server = FakeServer()

    private val serializer = MosaicSerializer()
    private val client = HttpClient(server.engine) { install(ContentNegotiation) { json(serializer.json) } }

    val module = module {
        single<MosaicRepository> {
            object : MosaicRepository by FakeMosaicRepository(GraphModel(persistentListOf(), "home")) {
                override suspend fun sendHttpRequest(url: String?, headers: Map<String, String>?, body: Any?, httpMethod: HttpMethod, timeouts: TimeoutsSchema?): Result<HttpResponse> = runCatching {
                    client.request(checkNotNull(url)) {
                        method = httpMethod
                        headers { headers?.forEach { (name, value) -> append(name, value) } }
                        body?.let {
                            contentType(ContentType.Application.Json)
                            setBody(it)
                        }
                    }
                }
            }
        }
    }

    fun answersWith(vararg tiles: TileSchema) =
        server.json(serializer.encodeToString(ListSerializer(PolymorphicSerializer(TileSchema::class)), tiles.toList()))
}
