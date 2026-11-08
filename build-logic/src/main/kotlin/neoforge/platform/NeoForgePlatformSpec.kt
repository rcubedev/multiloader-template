package neoforge.platform

import model.ModData
import neoforge.manifest.NeoForgeManifestSpec
import neoforge.dependency.NeoForgeDependencyHandler
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import javax.inject.Inject

abstract class NeoForgePlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer, objects: ObjectFactory,
                                                        providers: ProviderFactory,
                                                        layout: ProjectLayout) : PlatformSpec(tasks, objects, providers, layout) {
    override val manifestSpec = objects.newInstance<NeoForgeManifestSpec>(modData)
    override val dependencyHandler = NeoForgeDependencyHandler()

    fun manifest(configure: NeoForgeManifestSpec.() -> Unit) {
        manifestSpec.configure()
    }

    fun dependencies(configure: NeoForgeDependencyHandler.() -> Unit) {
        dependencyHandler.configure()
    }
}
