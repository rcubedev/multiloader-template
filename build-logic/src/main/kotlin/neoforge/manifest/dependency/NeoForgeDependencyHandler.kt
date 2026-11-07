package neoforge.manifest.dependency

import manifest.dependency.DependencyHandler
import model.version.VersionEntry

class NeoForgeDependencyHandler internal constructor() : DependencyHandler() {
    fun dependency(versionEntry: VersionEntry, configure: NeoForgeDependencyBuilder.() -> Unit) =
        add(NeoForgeDependencyBuilder(versionEntry.name, versionEntry.requiredRange).apply { side = versionEntry.side }, configure)
}
