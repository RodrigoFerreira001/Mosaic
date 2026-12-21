package dev.catbit.mosaic.gradle.pwa

import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction

/**
 * Rewrites the Wasm distribution in place into a Progressive Web App: writes the manifest, the
 * icons and the service worker, and wires them into the `index.html`. See [MosaicPwaExtension] for
 * what each input means.
 */
abstract class GenerateMosaicPwaTask : DefaultTask() {

    @get:Input
    abstract val pwaEnabled: Property<Boolean>

    @get:Input
    @get:Optional
    abstract val appName: Property<String>

    @get:Input
    @get:Optional
    abstract val shortName: Property<String>

    @get:Input
    @get:Optional
    abstract val appDescription: Property<String>

    @get:Input
    abstract val themeColor: Property<String>

    @get:Input
    abstract val backgroundColor: Property<String>

    @get:Input
    abstract val display: Property<String>

    @get:InputFile
    @get:Optional
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val icon: RegularFileProperty

    @get:Input
    abstract val crossOriginIsolation: Property<Boolean>

    @get:Input
    abstract val edgeToEdge: Property<Boolean>

    @get:Internal
    abstract val distributionDirectory: DirectoryProperty

    @TaskAction
    fun generate() {
        val name = appName.orNull
            ?: throw GradleException("mosaicPwa.name is required when mosaicPwa.enabled is true.")
        val iconFile = (icon.orNull ?: throw GradleException("mosaicPwa.icon is required when mosaicPwa.enabled is true."))
            .asFile

        MosaicPwaGenerator.generate(
            distribution = distributionDirectory.get().asFile,
            icon = iconFile,
            options = PwaOptions(
                name = name,
                shortName = shortName.getOrElse(name),
                description = appDescription.orNull,
                themeColor = themeColor.get(),
                backgroundColor = backgroundColor.get(),
                display = display.get(),
                crossOriginIsolation = crossOriginIsolation.get(),
                edgeToEdge = edgeToEdge.get(),
            ),
        )
    }
}
