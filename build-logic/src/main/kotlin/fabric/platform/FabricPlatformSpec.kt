package fabric.platform

import dotenv.DotEnv
import fabric.manifest.FabricManifestSpec
import fabric.dependency.FabricDependencyHandler
import model.ModData
import org.gradle.api.Action
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import publish.PublishSpec
import javax.inject.Inject

abstract class FabricPlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer, dotEnv: DotEnv) : PlatformSpec(tasks) {
    override val manifestSpec = objects.newInstance<FabricManifestSpec>(modData)
    override val dependencyHandler = objects.newInstance<FabricDependencyHandler>()
    override val publishSpec: PublishSpec = objects.newInstance<PublishSpec>(modData, dotEnv)

    fun manifest(configure: Action<in FabricManifestSpec>) {
        configure.execute(manifestSpec)
    }

    fun dependencies(configure: Action<in FabricDependencyHandler>) {
        configure.execute(dependencyHandler)
    }

    fun publish(configure: Action<in PublishSpec>) {
        configure.execute(publishSpec)
    }
}
