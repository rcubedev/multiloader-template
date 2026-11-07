package manifest

import model.ModData
import model.Side
import model.version.VersionEntry
import org.gradle.api.GradleException
import version.VersionRange

@ManifestDsl
abstract class ModManifestSpec(modData: ModData) {
    var id: String = modData.id
    var name: String = modData.name
    var version: String = modData.version
    var description: String = modData.description
    var license: String = modData.license
    var environment: Side = modData.environment
    var icon: String? = null

    var homepage: String? = null
    var sources: String? = modData.github
    var issues: String? = modData.issues

    internal var javaRange: VersionRange? = null
    internal val authors = modData.authors.toMutableList()
    internal val contributors = modData.contributors.toMutableList()

    fun java(versionEntry: VersionEntry) {
        java(versionEntry.requiredRange)
    }

    fun java(range: VersionRange) {
        javaRange = range
    }

    fun authors(vararg names: String) {
        authors.addAll(names)
    }

    fun contributors(vararg names: String) {
        contributors.addAll(names)
    }

    abstract fun provides(vararg ids: String)

    internal fun validate() {
        if (authors.isEmpty()) {
            throw GradleException("No authors set. Set mod.authors in properties or call authors(...) in $EXTENSION_NAME { }")
        }
    }

    companion object {
        const val EXTENSION_NAME = "manifest"
    }
}
