package dependency

import manifest.ManifestDsl
import model.version.VersionEntry
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import javax.inject.Inject

@ManifestDsl
abstract class DependencyHandler<D : Dependency> internal constructor(private val type: Class<D>) {
    @get:Inject
    protected abstract val objects: ObjectFactory

    private fun container() = objects.domainObjectContainer(type)

    val required: NamedDomainObjectContainer<D> = container()
    val optional: NamedDomainObjectContainer<D> = container()
    val suggested: NamedDomainObjectContainer<D> = container()
    val discouraged: NamedDomainObjectContainer<D> = container()
    val incompatible: NamedDomainObjectContainer<D> = container()

    protected open fun configureFromEntry(dependency: D, versionEntry: VersionEntry) {}

    fun required(id: String, configure: Action<in D>) = required.register(id, configure)
    fun optional(id: String, configure: Action<in D>) = optional.register(id, configure)
    fun suggested(id: String, configure: Action<in D>) = suggested.register(id, configure)
    fun discouraged(id: String, configure: Action<in D>) = discouraged.register(id, configure)
    fun incompatible(id: String, configure: Action<in D>) = incompatible.register(id, configure)

    @JvmOverloads
    fun required(versionEntry: VersionEntry, configure: Action<in D> = Action {}) = required(versionEntry.name, withEntry(versionEntry, configure))
    @JvmOverloads
    fun optional(versionEntry: VersionEntry, configure: Action<in D> = Action {}) = optional(versionEntry.name, withEntry(versionEntry, configure))
    @JvmOverloads
    fun suggested(versionEntry: VersionEntry, configure: Action<in D> = Action {}) = suggested(versionEntry.name, withEntry(versionEntry, configure))
    @JvmOverloads
    fun discouraged(versionEntry: VersionEntry, configure: Action<in D> = Action {}) = discouraged(versionEntry.name, withEntry(versionEntry, configure))
    @JvmOverloads
    fun incompatible(versionEntry: VersionEntry, configure: Action<in D> = Action {}) = incompatible(versionEntry.name, withEntry(versionEntry, configure))

    private fun fromEntry(dependency: D, versionEntry: VersionEntry) {
        dependency.range(versionEntry)
        dependency.version.set(versionEntry.version)
        dependency.modrinthVersion.set(versionEntry.modrinthVersion)
        dependency.modrinth.set(versionEntry.modrinth)
        dependency.curseforge.set(versionEntry.curseforge)
        configureFromEntry(dependency, versionEntry)
    }

    private fun withEntry(versionEntry: VersionEntry, configure: Action<in D>) = Action<D> {
        this@DependencyHandler.fromEntry(this, versionEntry)
        configure.execute(this)
    }
}
