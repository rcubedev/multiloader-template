import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaLibraryPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

class ModModulePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(JavaLibraryPlugin::class.java)

        val config = ProjectConfig(project)
        val javaVersion: Int = config["java_version"].toInt()

        project.extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
            //withSourcesJar()
            //withJavadocJar()
        }

        val sourceSets = config.getListOrNull("sourcesets")?.toSet() ?: setOf("main")
        val javaExtension = project.extensions.getByType<JavaPluginExtension>()

        sourceSets.forEach { ss ->
            project.configurations.create("sharedJava_$ss") {
                isCanBeResolved = false
                isCanBeConsumed = true
            }
            project.configurations.create("sharedResources_$ss") {
                isCanBeResolved = false
                isCanBeConsumed = true
            }

            val sourceSetProv = javaExtension.sourceSets.named(ss)
            project.artifacts {
                add("sharedJava_$ss", sourceSetProv.map { it.java.sourceDirectories })
                add("sharedResources_$ss", sourceSetProv.map { it.resources.sourceDirectories })
            }
        }
    }
}