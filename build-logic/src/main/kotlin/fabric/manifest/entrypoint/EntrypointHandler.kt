package fabric.manifest.entrypoint

import manifest.ManifestDsl
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

@ManifestDsl
abstract class EntrypointHandler @Inject constructor() {
    @get:Inject
    protected abstract val objects: ObjectFactory

    val groups: NamedDomainObjectContainer<EntrypointGroup> = objects.domainObjectContainer(EntrypointGroup::class.java)

    init {
        listOf("main", "client", "server").forEach { groups.register(it) }
    }

    @JvmOverloads
    fun main(value: String, configure: Action<in Entrypoint> = Action {}) = add("main", value, configure)

    @JvmOverloads
    fun client(value: String, configure: Action<in Entrypoint> = Action {}) = add("client", value, configure)

    @JvmOverloads
    fun server(value: String, configure: Action<in Entrypoint> = Action {}) = add("server", value, configure)

    fun custom(type: String, configure: Action<in EntrypointGroup> = Action {}) = groups.register(type, configure)

    private fun add(type: String, value: String, configure: Action<in Entrypoint>) =
        groups.named(type) { entrypoint(value, configure) }
}
