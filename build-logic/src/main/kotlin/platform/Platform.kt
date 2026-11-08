package platform

import config.ModuleConfig
import fabric.manifest.FabricManifestGenerator
import fabric.platform.FabricPlatformSpec
import manifest.ManifestGenerator
import model.ModData
import neoforge.manifest.NeoForgeManifestGenerator
import neoforge.platform.NeoForgePlatformSpec
import org.gradle.api.plugins.ExtensionContainer
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.create
import platform.model.PlatformType
import platform.registered.RegisteredPlatform

sealed class Platform<S : PlatformSpec>(val type: PlatformType) {
    abstract val manifestGenerator: ManifestGenerator<S>

    protected abstract fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData): S

    fun register(context: PlatformContext): RegisteredPlatform<S> {
        val spec = createSpec(context.project.extensions, context.project.tasks, context.modData)
        return RegisteredPlatform(this, spec, manifestGenerator.register(spec))
    }

    object Fabric : Platform<FabricPlatformSpec>(PlatformType.FABRIC) {
        override val manifestGenerator: ManifestGenerator<FabricPlatformSpec> get() = FabricManifestGenerator

        override fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData): FabricPlatformSpec =
            extensions.create<FabricPlatformSpec>(PlatformSpec.EXTENSION_NAME, modData, tasks)
    }

    object NeoForge : Platform<NeoForgePlatformSpec>(PlatformType.NEOFORGE) {
        override val manifestGenerator: ManifestGenerator<NeoForgePlatformSpec> get() = NeoForgeManifestGenerator

        override fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData): NeoForgePlatformSpec =
            extensions.create<NeoForgePlatformSpec>(PlatformSpec.EXTENSION_NAME, modData, tasks)
    }

    companion object {
        private val all by lazy { listOf(Fabric, NeoForge).associateBy { it.type } }

        operator fun get(platformType: PlatformType): Platform<*> = all[platformType] ?: error("Platform '$platformType' is not implemented yet")

        fun resolve(config: ModuleConfig): Platform<*> = get(PlatformType.resolve(config))
    }
}
