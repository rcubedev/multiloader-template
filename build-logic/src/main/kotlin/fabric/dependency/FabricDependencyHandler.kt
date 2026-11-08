package fabric.dependency

import dependency.DependencyHandler
import dependency.basic.BasicDependencyBuilder
import model.version.VersionEntry

class FabricDependencyHandler internal constructor() : DependencyHandler() {
    fun dependency(versionEntry: VersionEntry, configure: BasicDependencyBuilder.() -> Unit) =
        add(BasicDependencyBuilder(versionEntry.name, versionEntry.requiredRange), configure)
}
