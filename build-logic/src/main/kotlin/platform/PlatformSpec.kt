package platform

import manifest.ManifestDsl
import manifest.ModManifestSpec
import dependency.DependencyHandler
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.tasks.TaskContainer
import publish.PublishSpec
import javax.inject.Inject

@ManifestDsl
abstract class PlatformSpec(internal val tasks: TaskContainer) {
    internal abstract val manifestSpec: ModManifestSpec
    internal abstract val dependencyHandler: DependencyHandler<*>
    internal abstract val publishSpec: PublishSpec

    @get:Inject
    internal abstract val objects: ObjectFactory

    @get:Inject
    internal abstract val providers: ProviderFactory

    @get:Inject
    internal abstract val layout: ProjectLayout

    companion object {
        const val EXTENSION_NAME = "platform"
    }
}
