package neoforge.manifest

import dev.eav.tomlkt.Toml
import kotlinx.serialization.encodeToString
import manifest.ManifestGenerator
import manifest.registered.RegisteredManifest
import model.dependency.DependencyType
import neoforge.dependency.NeoForgeDependency
import neoforge.manifest.mod.NeoForgeMod
import neoforge.manifest.mod.creditsOf
import neoforge.platform.NeoForgePlatformSpec
import org.gradle.api.GradleException
import org.gradle.kotlin.dsl.register
import task.WriteTextFileTask

object NeoForgeManifestGenerator : ManifestGenerator<NeoForgePlatformSpec> {
    private val toml = Toml {}

    override fun register(spec: NeoForgePlatformSpec): RegisteredManifest {
        val outputDir = spec.objects.directoryProperty()
            .convention(spec.layout.buildDirectory.dir(ManifestGenerator.CONVENTION_DIR))

        val task = spec.tasks.register<WriteTextFileTask>("generateModManifest") {
            outputFile.set(outputDir.file("META-INF/neoforge.mods.toml"))
            text.set(spec.providers.provider { render(spec) })
        }
        return RegisteredManifest(task, outputDir)
    }

    private fun render(spec: NeoForgePlatformSpec): String = toml.encodeToString(build(spec))

    private fun build(spec: NeoForgePlatformSpec): NeoForgeManifest {
        val manifest = spec.manifestSpec
        manifest.validate()
        val depHandler = spec.dependencyHandler
        val dependencies = depHandler.required.toModel(DependencyType.REQUIRED) +
                depHandler.optional.toModel(DependencyType.OPTIONAL) +
                depHandler.suggested.toModel(DependencyType.SUGGESTED) +
                depHandler.discouraged.toModel(DependencyType.DISCOURAGED) +
                depHandler.incompatible.toModel(DependencyType.INCOMPATIBLE)

        val modHandler = manifest.modHandler
        val mainName = manifest.name.get()
        val allMods = listOf(modHandler.main) + modHandler.mods + modHandler.provided.get()

        val duplicates = allMods.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        if (duplicates.isNotEmpty()) throw GradleException("Duplicate mod ids: ${duplicates.joinToString(", ")}")

        val features = allMods
            .mapNotNull { mod -> mod.javaRange.orNull?.let { mod.id to NeoForgeManifest.Features(it.toMaven()) } }
            .toMap()

        return NeoForgeManifest(
            loaderVersion = manifest.loaderRange.get().toMaven(),
            license = manifest.license.get(),
            showAsResourcePack = manifest.showAsResourcePack.get(),
            showAsDataPack = manifest.showAsDataPack.get(),
            services = manifest.services.get(),
            issueTrackerURL = manifest.issues.orNull.orEmpty(),
            mods = allMods.map { it.toModel(mainName) },
            features = features,
            dependencies = if (dependencies.isEmpty()) emptyMap() else mapOf(manifest.id to dependencies),
            mixins = manifest.mixinHandler.mixins.map { NeoForgeManifest.Mixin(it.name) },
            accessTransformers = manifest.accessTransformers.get().map { NeoForgeManifest.AccessTransformer(it) }
        )
    }

    private fun Iterable<NeoForgeDependency>.toModel(type: DependencyType) = map {
        NeoForgeManifest.Dependency(
            modId = it.name,
            type = type.toNeoForge(),
            reason = it.reason.get(),
            versionRange = it.range.get().toMaven(),
            side = it.side.get(),
            ordering = it.ordering.get()
        )
    }

    private fun NeoForgeMod.toModel(mainName: String) = NeoForgeManifest.Mod(
        modId = id,
        namespace = namespace.get(),
        version = version.get(),
        displayName = displayName.get(),
        description = description.orNull ?: "Provided by '$mainName'",
        logoFile = logoFile.orNull.orEmpty(),
        logoBlur = logoBlur.get(),
        updateJsonURL = updateJsonUrl.orNull.orEmpty(),
        modURL = modUrl.orNull.orEmpty(),
        displayURL = displayUrl.orNull.orEmpty(),
        credits = creditsOf(credits.orNull, contributors.get()),
        authors = authors.get().joinToString(", ").ifEmpty { "Unknown" },
        enumExtensions = enumExtensions.orNull.orEmpty(),
        featureFlags = featureFlags.orNull.orEmpty()
    )

    private fun DependencyType.toNeoForge(): String = when (this) {
        DependencyType.REQUIRED -> "required"
        DependencyType.OPTIONAL, DependencyType.SUGGESTED -> "optional"
        DependencyType.DISCOURAGED -> "discouraged"
        DependencyType.INCOMPATIBLE -> "incompatible"
    }
}
