package platform.plugin

import config.ModuleConfig
import model.MetadataGenerator
import model.ModData
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.kotlin.dsl.getByName
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.withType
import org.gradle.language.jvm.tasks.ProcessResources
import platform.Platform
import plugin.ModModulePlugin

abstract class ModPlatformPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(ModModulePlugin::class.java)

        val modData = project.extensions.getByName<ModData>("modData")
        val moduleConfig = project.extensions.getByName<ModuleConfig>("moduleConfig")

        val platform = Platform.resolve(moduleConfig)
        val replacements = MetadataGenerator.DEFAULT.replacements(modData)

        val outputDir = project.layout.buildDirectory.dir("generated/modManifest")
        val manifestTask = platform.manifestGenerator.register(project.extensions, project.tasks, modData, outputDir)

        project.extensions.getByType<JavaPluginExtension>().sourceSets.named("main") {
            resources.srcDir(project.files(outputDir).builtBy(manifestTask))
        }

        project.tasks.withType<ProcessResources> {
            inputs.properties(replacements)
            filesMatching(listOf("pack.mcmeta", "*.mixins.json")) { expand(replacements) }
        }
    }
}
