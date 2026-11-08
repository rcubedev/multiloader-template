package fabric.manifest

import fabric.manifest.mixin.FabricMixinSpec
import fabric.platform.FabricPlatformSpec
import kotlinx.serialization.json.Json
import manifest.ManifestGenerator
import manifest.registered.RegisteredManifest
import model.Side
import model.dependency.DependencyType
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

        val dependencies = spec.dependencyHandler.specs.get()
        fun ranges(type: DependencyType) = dependencies
            .filter { it.type == type }
            .associate { it.id to it.range.toSemVer() }

        val contact = buildMap {
            manifest.homepage.orNull?.let { put("homepage", it) }
            manifest.sources.orNull?.let { put("sources", it) }
            manifest.issues.orNull?.let { put("issues", it) }
            putAll(manifest.contactHandler.entries)
        }

        return FabricManifest(
            id = manifest.id,
            version = manifest.version.get(),
            name = manifest.name.get(),
            description = manifest.description.get(),
            license = manifest.license.get(),
            icon = manifest.icon.orNull.orEmpty(),
            environment = manifest.environment.get(),
            entrypoints = manifest.entrypointHandler.specs
                .groupBy({ it.type }, { FabricManifest.Entrypoint(it.value, it.adapter) }),
            mixins = manifest.mixinHandler.specs.map {
                FabricManifest.Mixin(it.config, (it as? FabricMixinSpec)?.environment ?: Side.BOTH)
            },
            accessWidener = manifest.accessWidener.orNull.orEmpty(),
            authors = manifest.authors.get(),
            contributors = manifest.contributors.get(),
            contact = contact,
            provides = manifest.provides.get(),
            depends = ranges(DependencyType.REQUIRED) + (manifest.javaRange.orNull?.let { mapOf(JAVA to it.toSemVer()) } ?: emptyMap()),
            recommends = ranges(DependencyType.OPTIONAL),
            suggests = ranges(DependencyType.SUGGESTED),
            breaks = ranges(DependencyType.INCOMPATIBLE),
            conflicts = ranges(DependencyType.DISCOURAGED)
        )
    }
}

/*tasks.register<FabricModJsonV1Task>("generateModManifest") {
    outputFile.set(outputDir.map { it.file("fabric.mod.json") })
    json {
        modId = modData.id
        version = modData.version
        name = modData.name
        description = modData.description
        licenses = listOf(modData.license)
        environment = modData.environment.toFabric()
        modData.authors.forEach { author(it) }
        modData.contributors.forEach { contributor(it) }
        contactInformation.set(mapOf(
            "sources" to modData.github,
            "issues" to modData.issues
        ))
        modData.dependencies.explicit.entries.forEach { (mod, dependency) ->
            depends(mod, dependency.range.toSemVer().value)
        }
    }
}*/
/*private fun Side.toFabric(): String = when(this) {
    Side.BOTH -> "*"
    Side.CLIENT -> "client"
    Side.SERVER -> "server"
}*/
