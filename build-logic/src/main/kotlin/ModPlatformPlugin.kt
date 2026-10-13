import org.gradle.api.Plugin
import org.gradle.api.Project

abstract class ModPlatformPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(ModModulePlugin::class.java)
    }
}