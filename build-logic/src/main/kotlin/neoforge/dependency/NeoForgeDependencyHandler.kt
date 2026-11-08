package neoforge.dependency

import dependency.DependencyHandler
import model.version.VersionEntry
import version.VersionRange

class NeoForgeDependencyHandler internal constructor() : DependencyHandler<NeoForgeDependencyBuilder>() {
    override fun builder(id: String, range: VersionRange) = NeoForgeDependencyBuilder(id, range)
    override fun builder(versionEntry: VersionEntry) = super.builder(versionEntry).apply { side = versionEntry.side }
}
