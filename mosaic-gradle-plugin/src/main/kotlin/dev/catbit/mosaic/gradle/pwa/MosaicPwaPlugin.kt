package dev.catbit.mosaic.gradle.pwa

import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * Applies the `mosaicPwa` extension and registers `mosaicPwaAssets`, a task that runs right after
 * the `wasmJsBrowserDistribution` task of the project and turns its output into a Progressive Web
 * App. The task is skipped while `mosaicPwa.enabled` is `false`, so a build that does not opt in
 * produces exactly the same distribution as without the plugin. The flag is also an input of the
 * distribution task, as is `mosaicPwa.edgeToEdge`, so switching either re-runs that task and drops what the
 * other setting had written.
 */
class MosaicPwaPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val extension = project.extensions.create("mosaicPwa", MosaicPwaExtension::class.java)

        extension.enabled.convention(false)
        extension.display.convention("standalone")
        extension.themeColor.convention("#FFFFFF")
        extension.backgroundColor.convention("#FFFFFF")
        extension.crossOriginIsolation.convention(true)
        extension.edgeToEdge.convention(false)
        extension.distributionDirectory.convention(
            project.layout.buildDirectory.dir("dist/wasmJs/productionExecutable")
        )

        val assets = project.tasks.register("mosaicPwaAssets", GenerateMosaicPwaTask::class.java) { task ->
            task.group = "mosaic"
            task.description = "Turns the Wasm distribution into a Progressive Web App when mosaicPwa.enabled is true."
            task.pwaEnabled.set(extension.enabled)
            task.appName.set(extension.name)
            task.shortName.set(extension.shortName.orElse(extension.name))
            task.appDescription.set(extension.description)
            task.themeColor.set(extension.themeColor)
            task.backgroundColor.set(extension.backgroundColor)
            task.display.set(extension.display)
            task.icon.set(extension.icon)
            task.crossOriginIsolation.set(extension.crossOriginIsolation)
            task.edgeToEdge.set(extension.edgeToEdge)
            task.distributionDirectory.set(extension.distributionDirectory)
            task.onlyIf { task.pwaEnabled.get() }
            task.outputs.upToDateWhen { false }
        }

        project.tasks.matching { it.name == DISTRIBUTION_TASK }.configureEach { distribution ->
            distribution.inputs.property("mosaicPwaEnabled", extension.enabled)
            distribution.inputs.property("mosaicPwaEdgeToEdge", extension.edgeToEdge)
            distribution.finalizedBy(assets)
        }
    }

    private companion object {
        const val DISTRIBUTION_TASK = "wasmJsBrowserDistribution"
    }
}
