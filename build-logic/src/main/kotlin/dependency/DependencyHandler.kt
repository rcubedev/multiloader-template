package dependency

import manifest.ManifestDsl
import model.dependency.DependencyType
import model.version.VersionEntry
import org.gradle.api.Action
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.ProviderFactory
import version.VersionRange
import javax.inject.Inject

@ManifestDsl
abstract class DependencyHandler<B : DependencyBuilder<*>> @Inject internal constructor() {
    internal abstract val specs: ListProperty<DependencySpec>

    @get:Inject
    protected abstract val objects: ObjectFactory

    @get:Inject
    protected abstract val providers: ProviderFactory

    init {
        specs.finalizeValueOnRead()
    }

    protected abstract fun builder(id: String, range: VersionRange, type: DependencyType): B
    protected open fun builder(versionEntry: VersionEntry, type: DependencyType): B = builder(versionEntry.name, versionEntry.requiredRange, type).apply {
        modrinth.set(versionEntry.modrinth)
        curseforge.set(versionEntry.curseforge)
    }

    fun required(versionEntry: VersionEntry, configure: Action<in B> = Action {}) = add(builder(versionEntry, DependencyType.REQUIRED), configure)
    fun optional(versionEntry: VersionEntry, configure: Action<in B> = Action {}) = add(builder(versionEntry, DependencyType.OPTIONAL), configure)
    fun suggested(versionEntry: VersionEntry, configure: Action<in B> = Action {}) = add(builder(versionEntry, DependencyType.SUGGESTED), configure)
    fun discouraged(versionEntry: VersionEntry, configure: Action<in B> = Action {}) = add(builder(versionEntry, DependencyType.DISCOURAGED), configure)
    fun incompatible(versionEntry: VersionEntry, configure: Action<in B> = Action {}) = add(builder(versionEntry, DependencyType.INCOMPATIBLE), configure)

    fun required(id: String, range: VersionRange, configure: Action<in B> = Action {}) = add(builder(id, range, DependencyType.REQUIRED), configure)
    fun optional(id: String, range: VersionRange, configure: Action<in B> = Action {}) = add(builder(id, range, DependencyType.OPTIONAL), configure)
    fun suggested(id: String, range: VersionRange, configure: Action<in B> = Action {}) = add(builder(id, range, DependencyType.SUGGESTED), configure)
    fun discouraged(id: String, range: VersionRange, configure: Action<in B> = Action {}) = add(builder(id, range, DependencyType.DISCOURAGED), configure)
    fun incompatible(id: String, range: VersionRange, configure: Action<in B> = Action {}) = add(builder(id, range, DependencyType.INCOMPATIBLE), configure)

    protected fun add(builder: B, configure: Action<in B> = Action {}) {
        configure.execute(builder)
        specs.add(providers.provider { builder.build() })
    }
}
