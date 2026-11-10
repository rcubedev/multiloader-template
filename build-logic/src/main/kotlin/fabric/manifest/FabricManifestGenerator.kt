package fabric.manifest

import dependency.Dependency
import fabric.platform.FabricPlatformSpec
import kotlinx.serialization.json.Json
import manifest.ManifestGenerator
import manifest.registered.RegisteredManifest
import org.gradle.kotlin.dsl.register
import task.WriteTextFileTask

object FabricManifestGenerator : ManifestGenerator<FabricPlatformSpec> {
    private const val JAVA = "java"
    private val json = Json { prettyPrint = true; explicitNulls = false }

    override fun register(spec: FabricPlatformSpec): RegisteredManifest {
        val outputDir = spec.objects.directoryProperty()
            .convention(spec.layout.buildDirectory.dir(ManifestGenerator.CONVENTION_DIR))

        val task = spec.tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.file("fabric.mod.json"))
            text.set(spec.providers.provider { render(spec) })
        }
        return RegisteredManifest(task, outputDir)
    }

    private fun render(spec: FabricPlatformSpec): String = json.encodeToString(build(spec))

    private fun build(spec: FabricPlatformSpec): FabricManifest {
        val manifest = spec.manifestSpec
        manifest.validate()

        val handler = spec.dependencyHandler
        fun ranges(dependencies: Iterable<Dependency>) =
            dependencies.associate { it.name to it.range.get().toSemVer() }

        val contact = buildMap {
            manifest.homepage.orNull?.let { put("homepage", it) }
            manifest.sources.orNull?.let { put("sources", it) }
            manifest.issues.orNull?.let { put("issues", it) }
            manifest.contactHandler.contacts.forEach { put(it.name, it.value.get()) }
        }

        return FabricManifest(
            id = manifest.id,
            version = manifest.version.get(),
            name = manifest.name.get(),
            description = manifest.description.get(),
            license = manifest.license.get(),
            icon = manifest.icon.orNull.orEmpty(),
            environment = manifest.environment.get(),
            entrypoints = manifest.entrypointHandler.groups
                .associate { group -> group.name to group.entrypoints.map { FabricManifest.Entrypoint(it.name, it.adapter.orNull) } }
                .filterValues { it.isNotEmpty() },
            mixins = manifest.mixinHandler.mixins.map { FabricManifest.Mixin(it.name, it.environment.get()) },
            accessWidener = manifest.accessWidener.orNull.orEmpty(),
            authors = manifest.authors.get(),
            contributors = manifest.contributors.get(),
            contact = contact,
            provides = manifest.provides.get(),
            depends = ranges(handler.required) + (manifest.javaRange.orNull?.let { mapOf(JAVA to it.toSemVer()) } ?: emptyMap()),
            recommends = ranges(handler.optional),
            suggests = ranges(handler.suggested),
            breaks = ranges(handler.incompatible),
            conflicts = ranges(handler.discouraged)
        )
    }
}
