package fabric.manifest

import kotlinx.serialization.json.Json
import manifest.ManifestGenerator
import model.ModData
import model.Side
import org.gradle.api.file.Directory
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import task.WriteTextFileTask

object FabricManifestGenerator : ManifestGenerator {
    private val json = Json { prettyPrint = true; explicitNulls = false }

    override fun register(tasks: TaskContainer, modData: ModData, outputDir: Provider<Directory>): TaskProvider<*> =
        tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.map { it.file("fabric.mod.json") })
            text.set(json.encodeToString(build(modData)))
        }

    private fun build(data: ModData) = FabricManifest(
        id = data.id,
        version = data.version,
        name = data.name,
        description = data.description,
        license = data.license,
        environment = data.environment,
        mixins = listOf(
            FabricManifest.Mixin("${data.id}.mixins.json"),
            FabricManifest.Mixin("${data.id}.fabric.mixins.json"),
            FabricManifest.Mixin("${data.id}.client.mixins.json", environment = Side.CLIENT),
            FabricManifest.Mixin("${data.id}.client.fabric.mixins.json", environment = Side.CLIENT),
        ),
        authors = data.authors,
        contributors = data.contributors,
        contact = mapOf(
            "sources" to data.github,
            "issues" to data.issues
        ),
        depends = data.dependencies.explicit.mapValues { (_, dep) -> dep.range.toSemVer() }
    )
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