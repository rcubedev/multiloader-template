package manifest.dependency

import manifest.ManifestDsl
import manifest.dependency.basic.BasicDependencySpec
import model.dependency.DependencyType
import model.version.VersionEntry
import version.VersionRange

@ManifestDsl
open class DependencyHandler internal constructor() {
    internal val specs = mutableListOf<DependencySpec>()

    fun dependency(versionEntry: VersionEntry, type: DependencyType = DependencyType.REQUIRED, reason: String = "") =
        dependency(versionEntry.name, versionEntry.requiredRange, type, reason)

    fun dependency(id: String, range: VersionRange, type: DependencyType = DependencyType.REQUIRED, reason: String = "") {
        specs += BasicDependencySpec(id, type, range, reason)
    }

    protected fun <D : DependencyBuilder<*>> add(builder: D, configure: D.() -> Unit) {
        specs += builder.apply(configure).build()
    }
}
