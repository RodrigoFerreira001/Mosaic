package dev.catbit.mosaic.client.test.support

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

@OptIn(ExperimentalTestApi::class)
actual suspend fun ComposeUiTest.awaitWebResources() = Unit
