package neoforge.platform

import dotenv.DotEnv
import model.ModData
import neoforge.manifest.NeoForgeManifestSpec
import neoforge.dependency.NeoForgeDependencyHandler
import org.gradle.api.Action
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import publish.PublishSpec
import javax.inject.Inject

abstract class NeoForgePlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer, dotEnv: DotEnv) : PlatformSpec(tasks) {
    override val manifestSpec = objects.newInstance<NeoForgeManifestSpec>(modData)
    override val dependencyHandler = objects.newInstance<NeoForgeDependencyHandler>()
    override val publishSpec: PublishSpec = objects.newInstance<PublishSpec>(modData, dotEnv)

    fun manifest(configure: Action<in NeoForgeManifestSpec>) {
        configure.execute(manifestSpec)
    }

    fun dependencies(configure: Action<in NeoForgeDependencyHandler>) {
        configure.execute(dependencyHandler)
    }

    fun publish(configure: Action<in PublishSpec>) {
        configure.execute(publishSpec)
    }
}
