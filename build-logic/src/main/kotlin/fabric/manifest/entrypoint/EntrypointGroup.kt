package fabric.manifest.entrypoint

import manifest.ManifestDsl
import org.gradle.api.Action
import org.gradle.api.Named
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

@ManifestDsl
abstract class EntrypointGroup @Inject constructor() : Named {
    @get:Inject
    protected abstract val objects: ObjectFactory

    val entrypoints: NamedDomainObjectContainer<Entrypoint> = objects.domainObjectContainer(Entrypoint::class.java)

    @JvmOverloads
    fun entrypoint(value: String, configure: Action<in Entrypoint> = Action {}) = entrypoints.register(value, configure)
}
