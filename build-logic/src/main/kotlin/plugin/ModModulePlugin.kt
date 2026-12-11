package plugin

import model.ModData
import config.ModuleConfig
import ext.exclusive
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaLibraryPlugin
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType
import org.gradle.kotlin.dsl.maven
import org.gradle.kotlin.dsl.project
import org.gradle.kotlin.dsl.repositories
import org.gradle.kotlin.dsl.withType
import kotlin.text.uppercase

abstract class ModModulePlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply(JavaLibraryPlugin::class.java)

        val config = ModuleConfig(project)
        val modData = ModData(config)
        project.extensions.add("moduleConfig", config)
        project.extensions.add("modData", modData)

        project.configureRepositories()
        project.configureJava(modData)
        project.configureArchives(modData)
        project.configureVersion(modData)

        project.produceSharedSources(config)
        project.consumeParentSources(config)
    }

    private fun Project.configureJava(modData: ModData) {
        extensions.configure<JavaPluginExtension> {
            toolchain.languageVersion.set(JavaLanguageVersion.of(modData.java))
        }
        val compiler = extensions.getByType<JavaToolchainService>()
            .compilerFor { languageVersion.set(JavaLanguageVersion.of(COMPILER_JAVA)) }
        tasks.withType<JavaCompile>().configureEach {
            javaCompiler.set(compiler)
            options.release.set(modData.java)
        }
    }

    private fun Project.configureArchives(modData: ModData) =
        extensions.configure<BasePluginExtension> {
            archivesName.set("${modData.archiveName}-${modData.module}")
        }

    private fun Project.configureVersion(modData: ModData) {
        version = "${modData.version}+mc${modData.mc}"
    }

    private fun Project.configureRepositories() = repositories {
        mavenCentral()
        exclusive("https://repo.spongepowered.org/repository/maven-public", "Sponge") { includeGroupAndSubgroups("org.spongepowered") }
        exclusive("https://maven.parchmentmc.org", "ParchmentMC") { includeGroup("org.parchmentmc.data") }
        exclusive("https://www.cursemaven.com", "CurseForge") { includeGroup("curse.maven") }
        exclusive("https://api.modrinth.com/maven", "Modrinth") { includeGroup("maven.modrinth") }
        maven("https://maven.kikugie.dev/snapshots/") { name = "KikuGie Snapshots" }
        maven("https://maven.kikugie.dev/releases/") { name = "KikuGie Releases" }
    }

    private fun Project.produceSharedSources(config: ModuleConfig) {
        val sharedSets = resolveSharedSourceSets(config)
        val sourceSets = extensions.getByType<JavaPluginExtension>().sourceSets

        sharedSets.forEach { ss ->
            val sharedJava = configurations.consumable("sharedJava_$ss")
            val sharedResources = configurations.consumable("sharedResources_$ss")
            val generateTask = "stonecutterGenerate" + taskSuffix(ss)

            sourceSets.matching { it.name == ss }.configureEach {
                sharedJava.configure {
                    outgoing.artifacts(provider { java.srcDirs }) { builtBy(generateTask) }
                }
                // pass processed resources instead of unprocessed ones
                artifacts.add(sharedResources.name, provider { output.resourcesDir }) {
                    builtBy(processResourcesTaskName)
                }
                publishSharedBuckets(this)
            }
        }
    }

    private fun Project.publishSharedBuckets(set: SourceSet) =
        sharedBuckets(set).forEach { bucket ->
            configurations.consumable("shared_$bucket") {
                extendsFrom(configurations.named(bucket))
            }
        }

    private fun Project.consumeParentSources(config: ModuleConfig) {
        val sharedSets = resolveSharedSourceSets(config)
        val sourceSets = extensions.getByType<JavaPluginExtension>().sourceSets

        config.parents.forEach { module ->
            val parentProjectPath = ":$module:${config.version}"

            sharedSets.forEach { ss ->
                val javaDeps = configurations.dependencyScope("${module}Java_$ss")
                val resourceDeps = configurations.dependencyScope("${module}Resources_$ss")

                val parentJava = configurations.resolvable("${module}Java_${ss}Files") { extendsFrom(javaDeps) }
                val parentResources = configurations.resolvable("${module}Resources_${ss}Files") { extendsFrom(resourceDeps) }

                dependencies {
                    add(javaDeps.name, project(parentProjectPath, configuration = "sharedJava_$ss"))
                    add(resourceDeps.name, project(parentProjectPath, configuration = "sharedResources_$ss"))
                }

                sourceSets.matching { it.name == ss }.configureEach {
                    java.srcDirs(parentJava)
                    resources.srcDirs(parentResources)
                    consumeSharedBuckets(this, module, parentProjectPath)
                }

                /*project.tasks.withType<JavaCompile>().configureEach {
                    if (name != "compile${taskSuffix}Java") return@configureEach

                    dependsOn(parentStonecutterGenPath)
                }

                project.tasks.withType<ProcessResources>().configureEach {
                    if (name != "process${taskSuffix}Resources") return@configureEach

                    dependsOn(parentStonecutterGenPath)
                    from(parentResources)
                }*/
            }

//            dependencies { add("compileOnly", project(parentProjectPath)) }
        }
    }

    private fun Project.consumeSharedBuckets(set: SourceSet, module: String, parentProjectPath: String) =
        sharedBuckets(set).forEach { bucket ->
            val parentDeps = configurations.dependencyScope("${module}Shared_$bucket")
            dependencies { add(parentDeps.name, project(parentProjectPath, configuration = "shared_$bucket")) }
            configurations.named(bucket) { extendsFrom(parentDeps) }
        }

    private fun Project.sharedBuckets(set: SourceSet) =
        listOf(set.apiConfigurationName, set.compileOnlyApiConfigurationName).filter { it in configurations.names }

    private fun resolveSharedSourceSets(config: ModuleConfig): Set<String> =
        config.getListOrNull("sourcesets")?.toSet()
            ?: config.parents.firstNotNullOfOrNull { module -> config.getListOrNull("$module.sourcesets")?.toSet() }
            ?: setOf("main")

    private fun taskSuffix(sourceSet: String) = if (sourceSet == "main") "" else sourceSet.replaceFirstChar { it.uppercase() }

    private companion object {
        const val COMPILER_JAVA = 25
    }
}
