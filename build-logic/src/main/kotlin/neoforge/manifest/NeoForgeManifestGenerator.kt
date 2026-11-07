package neoforge.manifest

import dev.eav.tomlkt.Toml
import kotlinx.serialization.encodeToString
import manifest.ManifestGenerator
import model.ModData
import org.gradle.api.file.Directory
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import task.WriteTextFileTask

object NeoForgeManifestGenerator : ManifestGenerator {
    override fun register(tasks: TaskContainer, modData: ModData, outputDir: Provider<Directory>): TaskProvider<*> =
        tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.map { it.file("META-INF/neoforge.mods.toml") })
            text.set(render(modData))
        }

    private fun render(data: ModData): String = Toml.encodeToString(build(data))

    private fun build(data: ModData): NeoForgeManifest {
        val deps = data.dependencies.explicit

        return NeoForgeManifest(
            license = data.license,
            issueTrackerURL = data.issues,
            mods = listOf(
                NeoForgeManifest.Mod(
                    modId = data.id,
                    version = data.version,
                    displayName = data.name,
                    description = data.description,
                    credits = data.contributors.takeIf { it.isNotEmpty() }
                        ?.let { "Contributors: ${it.joinToString(", ")}}" }
                        ?: "",
                    authors = data.authors.joinToString(", ")
                )
            ),
            features = mapOf(data.id to NeoForgeManifest.Features(data.dependencies.java.range.toMaven())),
            dependencies = mapOf(
                data.id to deps
                    .filterKeys { it != "java" }
                    .map { (name, dep) ->
                        NeoForgeManifest.Dependency(
                            modId = name,
                            versionRange = dep.range.toMaven(),
                            side = dep.side
                        )
                    }
            ),
            mixins = listOf(
                NeoForgeManifest.Mixin("${data.id}.mixins.json"),
                NeoForgeManifest.Mixin("${data.id}.neoforge.mixins.json"),
                NeoForgeManifest.Mixin("${data.id}.client.mixins.json"),
                NeoForgeManifest.Mixin("${data.id}.client.neoforge.mixins.json")
            ),
        )
    }
}
