package dependency

import manifest.ManifestDsl
import model.dependency.DependencyType
import model.version.VersionEntry
import version.VersionRange

@ManifestDsl
abstract class DependencyHandler<B : DependencyBuilder<*>> internal constructor() {
    internal val specs = mutableListOf<DependencySpec>()

    protected abstract fun builder(id: String, range: VersionRange): B
    protected open fun builder(versionEntry: VersionEntry): B = builder(versionEntry.name, versionEntry.requiredRange)

    fun required(versionEntry: VersionEntry, configure: B.() -> Unit = {}) = add(builder(versionEntry), DependencyType.REQUIRED, configure)
    fun optional(versionEntry: VersionEntry, configure: B.() -> Unit = {}) = add(builder(versionEntry), DependencyType.OPTIONAL, configure)
    fun suggested(versionEntry: VersionEntry, configure: B.() -> Unit = {}) = add(builder(versionEntry), DependencyType.SUGGESTED, configure)
    fun discouraged(versionEntry: VersionEntry, configure: B.() -> Unit = {}) = add(builder(versionEntry), DependencyType.DISCOURAGED, configure)
    fun incompatible(versionEntry: VersionEntry, configure: B.() -> Unit = {}) = add(builder(versionEntry), DependencyType.INCOMPATIBLE, configure)

    fun required(id: String, range: VersionRange, configure: B.() -> Unit = {}) = add(builder(id, range), DependencyType.REQUIRED, configure)
    fun optional(id: String, range: VersionRange, configure: B.() -> Unit = {}) = add(builder(id, range), DependencyType.OPTIONAL, configure)
    fun suggested(id: String, range: VersionRange, configure: B.() -> Unit = {}) = add(builder(id, range), DependencyType.SUGGESTED, configure)
    fun discouraged(id: String, range: VersionRange, configure: B.() -> Unit = {}) = add(builder(id, range), DependencyType.DISCOURAGED, configure)
    fun incompatible(id: String, range: VersionRange, configure: B.() -> Unit = {}) = add(builder(id, range), DependencyType.INCOMPATIBLE, configure)

    protected fun add(builder: B, type: DependencyType, configure: B.() -> Unit = {}) {
        specs += builder.apply { this.type = type }.apply(configure).build()
    }
}
