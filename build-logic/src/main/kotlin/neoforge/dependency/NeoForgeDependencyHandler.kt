package neoforge.dependency

import dependency.DependencyHandler
import model.dependency.DependencyType
import model.version.VersionEntry
import org.gradle.kotlin.dsl.newInstance
import version.VersionRange
import javax.inject.Inject

abstract class NeoForgeDependencyHandler @Inject constructor() : DependencyHandler<NeoForgeDependencyBuilder>() {

    override fun builder(id: String, range: VersionRange, type: DependencyType) =
        objects.newInstance<NeoForgeDependencyBuilder>(id, range, type)

    override fun builder(versionEntry: VersionEntry, type: DependencyType) =
        super.builder(versionEntry, type).apply { side.set(versionEntry.side) }
}
