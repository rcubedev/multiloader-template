package fabric.platform

import fabric.manifest.FabricManifestSpec
import fabric.dependency.FabricDependencyHandler
import model.ModData
import org.gradle.api.Action
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import javax.inject.Inject

abstract class FabricPlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer) : PlatformSpec(tasks) {
    override val manifestSpec = objects.newInstance<FabricManifestSpec>(modData)
    override val dependencyHandler = objects.newInstance<FabricDependencyHandler>()

    fun manifest(configure: Action<in FabricManifestSpec>) {
        configure.execute(manifestSpec)
    }

    fun dependencies(configure: Action<in FabricDependencyHandler>) {
        configure.execute(dependencyHandler)
    }
}
