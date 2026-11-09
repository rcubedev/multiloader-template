package neoforge.platform

import model.ModData
import neoforge.manifest.NeoForgeManifestSpec
import neoforge.dependency.NeoForgeDependencyHandler
import org.gradle.api.Action
import org.gradle.api.tasks.TaskContainer
import org.gradle.kotlin.dsl.newInstance
import platform.PlatformSpec
import javax.inject.Inject

abstract class NeoForgePlatformSpec @Inject constructor(modData: ModData, tasks: TaskContainer) : PlatformSpec(tasks) {
    override val manifestSpec = objects.newInstance<NeoForgeManifestSpec>(modData)
    override val dependencyHandler = objects.newInstance<NeoForgeDependencyHandler>()

    fun manifest(configure: Action<in NeoForgeManifestSpec>) {
        configure.execute(manifestSpec)
    }

    fun dependencies(configure: Action<in NeoForgeDependencyHandler>) {
        configure.execute(dependencyHandler)
    }
}
