package platform

import config.ModuleConfig
import dotenv.DotEnv
import fabric.manifest.FabricManifestGenerator
import fabric.platform.FabricPlatformSpec
import fabric.plugin.project.LoomCompatProjectExtension
import manifest.ManifestGenerator
import model.ModData
import neoforge.manifest.NeoForgeManifestGenerator
import neoforge.platform.NeoForgePlatformSpec
import org.gradle.api.Project
import org.gradle.api.plugins.ExtensionContainer
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.TaskContainer
import org.gradle.jvm.tasks.Jar
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import platform.model.PlatformType
import platform.registered.RegisteredPlatform

sealed class Platform<S : PlatformSpec>(val type: PlatformType) {
    abstract val manifestGenerator: ManifestGenerator<S>

    protected abstract fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, dotEnv: DotEnv): S

    internal abstract fun jar(project: Project): Provider<out Jar>

    fun register(context: PlatformContext): RegisteredPlatform<S> {
        val dotEnv = context.project.extensions.getByType<DotEnv>()
        val spec = createSpec(context.project.extensions, context.project.tasks, context.modData, dotEnv)
        return RegisteredPlatform(this, spec, manifestGenerator.register(spec), context.project)
    }

    object Fabric : Platform<FabricPlatformSpec>(PlatformType.FABRIC) {
        override val manifestGenerator: ManifestGenerator<FabricPlatformSpec> get() = FabricManifestGenerator

        override fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, dotEnv: DotEnv): FabricPlatformSpec =
            extensions.create<FabricPlatformSpec>(PlatformSpec.EXTENSION_NAME, modData, tasks, dotEnv)

        override fun jar(project: Project) = project.provider {
            project.extensions.getByType<LoomCompatProjectExtension>().modJar
        }.flatMap { it }
    }

    object NeoForge : Platform<NeoForgePlatformSpec>(PlatformType.NEOFORGE) {
        override val manifestGenerator: ManifestGenerator<NeoForgePlatformSpec> get() = NeoForgeManifestGenerator

        override fun createSpec(extensions: ExtensionContainer, tasks: TaskContainer, modData: ModData, dotEnv: DotEnv): NeoForgePlatformSpec =
            extensions.create<NeoForgePlatformSpec>(PlatformSpec.EXTENSION_NAME, modData, tasks, dotEnv)

        override fun jar(project: Project) = project.tasks.named<Jar>("jar")
    }

    companion object {
        private val all by lazy { listOf(Fabric, NeoForge).associateBy { it.type } }

        operator fun get(platformType: PlatformType): Platform<*> = all[platformType] ?: error("Platform '$platformType' is not implemented yet")

        fun resolve(config: ModuleConfig): Platform<*> = get(PlatformType.resolve(config))
    }
}
