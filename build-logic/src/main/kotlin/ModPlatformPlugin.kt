import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.withType
import org.gradle.language.jvm.tasks.ProcessResources

abstract class ModPlatformPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(ModModulePlugin::class.java)

        val config = ProjectConfig(project)
        val modData = ModData(config)

        val fabricMetadata = MetadataGenerator.CompositeMetadata.FabricCompositeMetadata(modData).replacer
        val neoForgeMetadata = MetadataGenerator.CompositeMetadata.NeoForgeCompositeMetadata(modData).replacer

        project.tasks.withType<ProcessResources> {
            inputs.property("fabricMetadata", fabricMetadata)
            inputs.property("neoForgeMetadata", neoForgeMetadata)

            filesMatching(listOf("pack.mcmeta", "fabric.mod.json", "*.mixins.json")) {
                expand(fabricMetadata)
            }

            filesMatching("META-INF/neoforge.mods.toml") {
                expand(neoForgeMetadata)
            }
        }
    }
}