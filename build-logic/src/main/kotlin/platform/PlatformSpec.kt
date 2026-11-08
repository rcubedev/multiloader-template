package platform

import manifest.ManifestDsl
import manifest.ModManifestSpec
import dependency.DependencyHandler
import org.gradle.api.file.ProjectLayout
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ProviderFactory
import org.gradle.api.tasks.TaskContainer

@ManifestDsl
abstract class PlatformSpec(
    internal val tasks: TaskContainer,
    internal val objects: ObjectFactory,
    internal val providers: ProviderFactory,
    internal val layout: ProjectLayout
) {
    internal abstract val manifestSpec: ModManifestSpec
    internal abstract val dependencyHandler: DependencyHandler<*>

    companion object {
        const val EXTENSION_NAME = "platform"
    }
}
