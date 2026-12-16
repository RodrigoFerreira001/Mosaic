package dev.catbit.mosaic.sample.client

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.catbit.mosaic.client.application.MosaicApplication
import dev.catbit.mosaic.client.application.MosaicNavigationConfig
import dev.catbit.mosaic.client.application.MosaicColorScheme
import dev.catbit.mosaic.client.application.mosaicDependencyInjectionConfig
import dev.catbit.mosaic.client.application.mosaicThemeConfig
import dev.catbit.mosaic.client.ui.theme.MosaicColorMode
import dev.catbit.mosaic.sample.client.sdui.tiles.code.code_viewer.CodeViewerTileDefinition
import dev.catbit.mosaic.sample.client.sdui.tiles.navigation.adaptive_navigation.AdaptiveNavigationTileDefinition
import dev.catbit.mosaic.sample.client.sdui.triggers.OnAdaptiveNavigationItemClickEventTriggerDefinition
import dev.catbit.mosaic.sample.client.ui.theme.SampleTypography
import dev.catbit.mosaic.sample.client.ui.theme.darkColorScheme
import dev.catbit.mosaic.sample.client.ui.theme.lightColorScheme
import mosaic.sample_client.shared.generated.resources.Res
import mosaic.sample_client.shared.generated.resources.ic_mosaic_logo
import org.jetbrains.compose.resources.vectorResource
import org.koin.dsl.module

@Composable
fun App(navigationConfig: MosaicNavigationConfig = MosaicNavigationConfig()) {
    MosaicApplication(
        applicationId = "MosaicSample",
        baseUrl = BuildConfig.BASE_URL,
        dependencyInjectionConfig = mosaicDependencyInjectionConfig(
            additionalKoinModule = module {
                single { MosaicColorMode().apply { setMode(MosaicColorMode.ColorMode.LIGHT) } }
            },
            tileDefinitions = listOf(
                AdaptiveNavigationTileDefinition,
                CodeViewerTileDefinition,
            ),
            eventTriggerDefinition = listOf(
                OnAdaptiveNavigationItemClickEventTriggerDefinition
            ),
            drawableResources = mapOf(
                "mosaic_logo" to Res.drawable.ic_mosaic_logo
            )
        ),
        themeConfig = mosaicThemeConfig(
            colorScheme = MosaicColorScheme(
                lightColorScheme = lightColorScheme,
                darkColorScheme = darkColorScheme
            ),
            typography = SampleTypography()
        ),
        navigationConfig = navigationConfig,
        appSplash = {
            Image(
                modifier = Modifier.height(128.dp),
                imageVector = vectorResource(Res.drawable.ic_mosaic_logo),
                contentDescription = "Mosaic logo"
            )
        }
    )
}