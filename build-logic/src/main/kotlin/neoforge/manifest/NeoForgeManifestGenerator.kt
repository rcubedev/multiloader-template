package neoforge.manifest

import dev.eav.tomlkt.Toml
import kotlinx.serialization.encodeToString
import manifest.ManifestGenerator
import manifest.registered.RegisteredManifest
import model.dependency.DependencyType
import neoforge.dependency.NeoForgeDependency
import neoforge.manifest.mod.NeoForgeModSpec
import neoforge.platform.NeoForgePlatformSpec
import org.gradle.kotlin.dsl.register
import task.WriteTextFileTask
import version.VersionRangeParser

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
        val handler = spec.dependencyHandler
        val dependencies = handler.required.toModel(DependencyType.REQUIRED) +
                handler.optional.toModel(DependencyType.OPTIONAL) +
                handler.suggested.toModel(DependencyType.SUGGESTED) +
                handler.discouraged.toModel(DependencyType.DISCOURAGED) +
                handler.incompatible.toModel(DependencyType.INCOMPATIBLE)

        val allMods = manifest.modHandler.specs.get()
        val features = allMods
            .mapNotNull { mod -> mod.javaRange?.let { mod.id to NeoForgeManifest.Features(it.toMaven()) } }
            .toMap()

        return NeoForgeManifest(
            loaderVersion = VersionRangeParser.parse(manifest.loaderVersion.get()).toMaven(),
            license = manifest.license.get(),
            showAsResourcePack = manifest.showAsResourcePack.get(),
            showAsDataPack = manifest.showAsDataPack.get(),
            services = manifest.services.get(),
            issueTrackerURL = manifest.issues.orNull.orEmpty(),
            mods = allMods.map { it.toModel(manifest.name.get()) },
            features = features,
            dependencies = if (dependencies.isEmpty()) emptyMap() else mapOf(manifest.id to dependencies),
            mixins = manifest.mixinHandler.specs.map { NeoForgeManifest.Mixin(it.config) },
            accessTransformers = manifest.accessTransformers.get().map { NeoForgeManifest.AccessTransformer(it) }
        )
    }

    private fun Iterable<NeoForgeDependency>.toModel(type: DependencyType) = map {
        NeoForgeManifest.Dependency(
            modId = it.name,
            type = type.toNeoForge(),
            reason = it.reason.get(),
            versionRange = it.range.get().toMaven(),
            side = it.side.get()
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
