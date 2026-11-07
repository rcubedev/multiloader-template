package neoforge.manifest

import dev.eav.tomlkt.Toml
import kotlinx.serialization.encodeToString
import manifest.ManifestGenerator
import manifest.ModManifestSpec
import model.ModData
import model.Side
import model.dependency.DependencyType
import neoforge.manifest.dependency.NeoForgeDependencySpec
import neoforge.manifest.mod.NeoForgeModSpec
import org.gradle.api.file.Directory
import org.gradle.api.plugins.ExtensionContainer
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.api.tasks.TaskProvider
import org.gradle.kotlin.dsl.*
import task.WriteTextFileTask
import version.VersionRangeParser

object NeoForgeManifestGenerator : ManifestGenerator {
    private val toml = Toml {}

    override fun register(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, outputDir: Provider<Directory>): TaskProvider<*> {
        val spec = extensions.create<NeoForgeManifestSpec>(ModManifestSpec.EXTENSION_NAME, modData)
        return tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.map { it.file("META-INF/neoforge.mods.toml") })
            text.set(project.provider { render(spec) })
        }
    }

    private fun render(spec: NeoForgeManifestSpec): String = toml.encodeToString(build(spec))

    private fun build(spec: NeoForgeManifestSpec): NeoForgeManifest {
        spec.validate()
        val dependencies = spec.dependencyHandler.specs.map {
            NeoForgeManifest.Dependency(
                modId = it.id,
                type = it.type.toNeoForge(),
                reason = it.reason,
                versionRange = it.range.toMaven(),
                side = (it as? NeoForgeDependencySpec)?.side ?: Side.BOTH
            )
        }

        val allMods = spec.modHandler.specs
        val features = allMods
            .mapNotNull { mod -> mod.javaRange?.let { mod.id to NeoForgeManifest.Features(it.toMaven()) } }
            .toMap()

        return NeoForgeManifest(
            loaderVersion = VersionRangeParser.parse(spec.loaderVersion).toMaven(),
            license = spec.license,
            showAsResourcePack = spec.showAsResourcePack,
            showAsDataPack = spec.showAsDataPack,
            services = spec.services,
            issueTrackerURL = spec.issues.orEmpty(),
            mods = allMods.map { it.toModel(spec.name) },
            features = features,
            dependencies = if (dependencies.isEmpty()) emptyMap() else mapOf(spec.id to dependencies),
            mixins = spec.mixinHandler.specs.map { NeoForgeManifest.Mixin(it.config) },
            accessTransformers = spec.accessTransformers.map { NeoForgeManifest.AccessTransformer(it) }
        )
    }

    private fun NeoForgeModSpec.toModel(mainName: String) = NeoForgeManifest.Mod(
        modId = id,
        namespace = namespace,
        version = version,
        displayName = displayName,
        description = description ?: "Provided by '$mainName'",
        logoFile = logoFile.orEmpty(),
        logoBlur = logoBlur,
        updateJsonURL = updateJsonUrl.orEmpty(),
        modURL = modUrl.orEmpty(),
        displayURL = displayUrl.orEmpty(),
        credits = credits.orEmpty(),
        authors = authors,
        enumExtensions = enumExtensions.orEmpty(),
        featureFlags = featureFlags.orEmpty()
    )

    private fun DependencyType.toNeoForge(): String = when (this) {
        DependencyType.REQUIRED -> "required"
        DependencyType.OPTIONAL, DependencyType.SUGGESTED -> "optional"
        DependencyType.DISCOURAGED -> "discouraged"
        DependencyType.INCOMPATIBLE -> "incompatible"
    }
}
