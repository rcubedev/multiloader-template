package fabric.platform

import fabric.manifest.FabricManifestSpec
import fabric.dependency.FabricDependencyHandler
import model.ModData
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import javax.inject.Inject

abstract class FabricPlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer, objects: ObjectFactory,
                                                      providers: ProviderFactory,
                                                      layout: ProjectLayout) : PlatformSpec(tasks, objects, providers, layout) {
    override val manifestSpec = objects.newInstance<FabricManifestSpec>(modData)
    override val dependencyHandler = FabricDependencyHandler()

    fun manifest(configure: FabricManifestSpec.() -> Unit) {
        manifestSpec.configure()
    }

    fun dependencies(configure: FabricDependencyHandler.() -> Unit) {
        dependencyHandler.configure()
    }
}
