package fabric.manifest

import fabric.manifest.mixin.FabricMixinSpec
import kotlinx.serialization.json.Json
import manifest.ManifestGenerator
import manifest.ModManifestSpec
import model.ModData
import model.Side
import model.dependency.DependencyType
import org.gradle.api.file.Directory
import org.gradle.api.plugins.ExtensionContainer
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import task.WriteTextFileTask

object FabricManifestGenerator : ManifestGenerator {
    private const val JAVA = "java"
    private val json = Json { prettyPrint = true; explicitNulls = false }

    override fun register(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, outputDir: Provider<Directory>): TaskProvider<*> {
        val spec = extensions.create<FabricManifestSpec>(ModManifestSpec.EXTENSION_NAME, modData)
        return tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.map { it.file("fabric.mod.json") })
            text.set(project.provider { render(spec) })
        }
    }

    private fun render(spec: FabricManifestSpec): String = json.encodeToString(build(spec))

    private fun build(spec: FabricManifestSpec): FabricManifest {
        spec.validate()

        val dependencies = spec.dependencyHandler.specs
        fun ranges(type: DependencyType) = dependencies
            .filter { it.type == type }
            .associate { it.id to it.range.toSemVer() }

        val contact = buildMap {
            spec.homepage?.let { put("homepage", it) }
            spec.sources?.let { put("sources", it) }
            spec.issues?.let { put("issues", it) }
            putAll(spec.contactHandler.entries)
        }

        return FabricManifest(
            id = spec.id,
            version = spec.version,
            name = spec.name,
            description = spec.description,
            license = spec.license,
            icon = spec.icon.orEmpty(),
            environment = spec.environment,
            entrypoints = spec.entrypointHandler.specs
                .groupBy({ it.type }, { FabricManifest.Entrypoint(it.value, it.adapter) }),
            mixins = spec.mixinHandler.specs.map {
                FabricManifest.Mixin(it.config, (it as? FabricMixinSpec)?.environment ?: Side.BOTH)
            },
            accessWidener = spec.accessWidener.orEmpty(),
            authors = spec.authors,
            contributors = spec.contributors,
            contact = contact,
            provides = spec.provides,
            depends = ranges(DependencyType.REQUIRED) + (spec.javaRange?.let { mapOf(JAVA to it.toSemVer()) } ?: emptyMap()),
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
