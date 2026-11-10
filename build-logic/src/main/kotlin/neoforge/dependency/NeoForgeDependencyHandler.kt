package neoforge.dependency

import dependency.DependencyHandler
import model.version.VersionEntry
import javax.inject.Inject

abstract class NeoForgeDependencyHandler @Inject constructor() : DependencyHandler<NeoForgeDependency>(NeoForgeDependency::class.java) {

    override fun configureFromEntry(dependency: NeoForgeDependency, versionEntry: VersionEntry) = with(dependency) {
        side.set(versionEntry.side)
    }
}
