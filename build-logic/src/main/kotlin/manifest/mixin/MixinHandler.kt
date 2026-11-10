package manifest.mixin

import manifest.ManifestDsl
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

@ManifestDsl
abstract class MixinHandler<M : Mixin> internal constructor(type: Class<M>) {
    @get:Inject
    protected abstract val objects: ObjectFactory

    val mixins: NamedDomainObjectContainer<M> = objects.domainObjectContainer(type)

    @JvmOverloads
    fun mixin(config: String, configure: Action<in M> = Action {}) = mixins.register(config, configure)
}
