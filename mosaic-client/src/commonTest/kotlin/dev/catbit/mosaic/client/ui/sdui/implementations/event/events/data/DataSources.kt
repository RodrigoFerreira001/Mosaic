package dev.catbit.mosaic.client.ui.sdui.implementations.event.events.data

import dev.catbit.mosaic.client.data.repository.MosaicRepository
import dev.catbit.mosaic.client.test.support.EventHarness
import dev.catbit.mosaic.client.test.support.FakeMosaicRepository
import dev.catbit.mosaic.client.ui.sdui.foundation.data_holder.ApplicationDataHolder
import dev.catbit.mosaic.core.data.models.graph.GraphModel
import kotlinx.collections.immutable.persistentListOf
import org.koin.dsl.module

/** A storage whose every read and write fails, as a broken database would. */
val failingStorage = module {
    single<MosaicRepository> { FakeMosaicRepository(GraphModel(entries = persistentListOf(), startEntryId = "home")) }
}

val EventHarness.applicationData get() = screen.koin.get<ApplicationDataHolder>()

val EventHarness.repository get() = screen.koin.get<MosaicRepository>()
