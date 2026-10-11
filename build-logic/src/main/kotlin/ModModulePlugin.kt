import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.JavaLibraryPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.project
import org.gradle.language.jvm.tasks.ProcessResources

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

        // produce
        sourceSets.forEach { ss ->
            project.configurations.create("sharedJava_$ss") {
                isCanBeResolved = false
                isCanBeConsumed = true
            }
            project.configurations.create("sharedResources_$ss") {
                isCanBeResolved = false
                isCanBeConsumed = true
            }

            javaExtension.sourceSets.maybeCreate(ss) // fixme might break loom split sources, needs testing

            javaExtension.sourceSets.named(ss) {
                project.artifacts {
                    java.sourceDirectories.forEach { dir ->
                        add("sharedJava_$ss", dir)
                    }
                    resources.sourceDirectories.forEach { dir ->
                        add("sharedResources_$ss", dir)
                    }
                }
            }
        }

        // consume
        val inheritedModules = config.getInheritChain().apply { removeFirst() }

        inheritedModules.forEach { module ->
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
                val parentStonecutterGen = parentProject.tasks.named("stonecutterGenerate")

                project.tasks.named<JavaCompile>("compile${taskSuffix}Java") {
                    dependsOn(parentJava)
                    dependsOn(parentStonecutterGen)
                    source(parentJava)
                }

                project.tasks.named<ProcessResources>("process${taskSuffix}Resources") {
                    dependsOn(parentResources)
                    dependsOn(parentStonecutterGen)
                    from(parentResources)
                }
            }

            project.dependencies {
                add("compileOnly", parentProject)
            }
        }
    }
}