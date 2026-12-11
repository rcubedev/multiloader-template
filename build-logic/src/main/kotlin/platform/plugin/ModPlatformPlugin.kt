package platform.plugin

import config.ModuleConfig
import dotenv.plugin.DotEnvPlugin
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
import platform.PlatformContext
import plugin.ModModulePlugin
import publish.ModPublisher

abstract class ModPlatformPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(ModModulePlugin::class.java)
        project.pluginManager.apply(DotEnvPlugin::class.java)

        val modData = project.extensions.getByName<ModData>("modData")
        val moduleConfig = project.extensions.getByName<ModuleConfig>("moduleConfig")

        val registered = Platform.resolve(moduleConfig).register(PlatformContext(project, modData))
        val replacements = MetadataGenerator.DEFAULT.replacements(modData)

        ModPublisher.register(project, registered, modData)

        project.extensions.getByType<JavaPluginExtension>().sourceSets.named("main") {
            resources.srcDir(project.files(registered.manifest.outputDir).builtBy(registered.manifest.task))
        }

        project.tasks.withType<ProcessResources>().configureEach {
            inputs.properties(replacements)
            filesMatching(listOf("pack.mcmeta", "*.mixins.json")) { expand(replacements) }
        }
    }
}
