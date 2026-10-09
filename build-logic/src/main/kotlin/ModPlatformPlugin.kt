import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.project
import org.gradle.language.jvm.tasks.ProcessResources

class ModPlatformPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(ModModulePlugin::class.java)

        val config = ProjectConfig(project)
        val directInheritedModules = config.getListOrNull("inherit")?.toSet().orEmpty()
        val sourceSets = config.getListOrNull("sourcesets")?.toSet() ?: setOf("main")

        directInheritedModules.forEach { module ->
            val parentProjectPath = ":$module:${config.version}"
            val parentProject = project.project(parentProjectPath)

            sourceSets.forEach { ss ->
                val parentJava = project.configurations.create("${module}Java_$ss") {
                    isCanBeResolved = true
                    isCanBeConsumed = false
                }
                val parentResources = project.configurations.create("${module}Resources_$ss") {
                    isCanBeResolved = true
                    isCanBeConsumed = false
                }

                project.dependencies {
                    add("${module}Java_$ss", project(parentProjectPath, configuration = "sharedJava_$ss"))
                    add("${module}Resources_$ss", project(parentProjectPath, configuration = "sharedResources_$ss"))
                }

                val taskSuffix = if (ss == "main") "" else ss.replaceFirstChar { it.uppercase() }

                project.tasks.named<JavaCompile>("compile${taskSuffix}Java") {
                    dependsOn(parentJava)
                    source(parentJava)
                }

                project.tasks.named<ProcessResources>("process${taskSuffix}Resources") {
                    dependsOn(parentResources)
                    from(parentResources)
                }
            }

            project.dependencies {
                add("compileOnlyApi", parentProject)
            }
        }
    }
}