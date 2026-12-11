package publish

import dependency.Dependency
import dependency.DependencyHandler
import me.modmuss50.mpp.ModPublishExtension
import me.modmuss50.mpp.MppPlugin
import me.modmuss50.mpp.PlatformDependency.DependencyType
import me.modmuss50.mpp.platforms.curseforge.CurseforgeDependency
import me.modmuss50.mpp.platforms.modrinth.ModrinthDependency
import me.modmuss50.mpp.platforms.modrinth.ModrinthEnvironment
import model.ModData
import model.Side
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.newInstance
import platform.registered.RegisteredPlatform

object ModPublisher {

    private const val MODRINTH_STAGING_API = "https://staging-api.modrinth.com/v2"

    fun register(project: Project, registered: RegisteredPlatform<*>, modData: ModData) {
        project.pluginManager.apply(MppPlugin::class.java)

        val spec = registered.spec
        val platform = registered.platform.type

        val publish = spec.publishSpec
        val handler = spec.dependencyHandler
        val objects = spec.objects

        project.extensions.configure<ModPublishExtension> {
            file.set(registered.jar.flatMap { it.archiveFile })
            dryRun.set(publish.dryRun)
            type.set(publish.releaseType)
            changelog.set(publish.changelog)
            version.set(modData.version)
            modLoaders.add(platform.module)
            displayName.set("${modData.name} ${modData.version} for ${platform.friendlyName} ${modData.mc}")

            modrinth {
                apiEndpoint.convention(publish.modrinthStaging.filter { it }.map { MODRINTH_STAGING_API })
                accessToken.set(publish.modrinthToken)
                projectId.set(publish.modrinthProjectId)
                minecraftVersions.add(modData.mc)
                environment.set(modData.environment.toModrinth())
                dependencies.addAll(publish.modrinthStaging.map { staging ->
                    if (staging) return@map emptyList()
                    handler.relations().mapNotNull { (dependency, type) ->
                        val slug = dependency.modrinth.orNull ?: return@mapNotNull null
                        objects.newInstance<ModrinthDependency>().apply {
                            this.type.set(type)
                            this.slug.set(slug)
                        }
                    }.distinctBy { it.slug.get() }
                })
            }

            curseforge {
                accessToken.set(publish.curseforgeToken)
                projectId.set(publish.curseforgeProjectId)
                minecraftVersions.add(modData.mc)
                client.set(modData.environment != Side.SERVER)
                server.set(modData.environment != Side.CLIENT)
                dependencies.addAll(spec.providers.provider {
                    handler.relations().mapNotNull { (dependency, type) ->
                        val slug = dependency.curseforge.orNull ?: return@mapNotNull null
                        objects.newInstance<CurseforgeDependency>().apply {
                            this.type.set(type)
                            this.slug.set(slug)
                        }
                    }.distinctBy { it.slug.get() }
                })
            }

            project.tasks.named("publishCurseforge") {
                onlyIf("Curseforge has no staging server") { !publish.modrinthStaging.get() }
            }
        }
    }


    private fun DependencyHandler<*>.relations(): List<Pair<Dependency, DependencyType>> =
        buildList {
            required.mapTo(this) { it to if (it.embedded.get()) DependencyType.EMBEDDED else DependencyType.REQUIRED }
            optional.mapTo(this) { it to DependencyType.OPTIONAL }
            suggested.mapTo(this) { it to DependencyType.OPTIONAL }
            incompatible.mapTo(this) { it to DependencyType.INCOMPATIBLE }
        }

    private fun Side.toModrinth() = when (this) {
        Side.BOTH -> ModrinthEnvironment.CLIENT_AND_SERVER
        Side.CLIENT -> ModrinthEnvironment.CLIENT_ONLY
        Side.SERVER -> ModrinthEnvironment.SERVER_ONLY
    }
}
