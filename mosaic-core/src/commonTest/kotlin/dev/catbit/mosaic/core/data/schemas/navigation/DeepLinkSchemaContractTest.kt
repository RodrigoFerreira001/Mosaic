package dev.catbit.mosaic.core.data.schemas.navigation

import dev.catbit.mosaic.core.test.Contract
import kotlin.test.Test
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf

class DeepLinkSchemaContractTest {

    @Test
    fun deepLinkSchemaTravelsWithEveryField() = Contract.assertRoundTrip(
        DeepLinkSchema.serializer(),
        DeepLinkSchema(
            pattern = "pattern",
            route = persistentListOf(RouteStep(
                screenId = "screenId",
                navigatorId = "navigatorId",
                arguments = persistentMapOf("key" to "value")
            ))
        ),
        "pattern", "route"
    )
}
