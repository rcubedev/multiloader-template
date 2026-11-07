package neoforge.manifest.dependency

import manifest.dependency.DependencyBuilder
import model.dependency.DependencyType
import model.Side
import version.VersionRange

class NeoForgeDependencyBuilder(private val id: String, private val range: VersionRange) : DependencyBuilder<NeoForgeDependencySpec> {
    override var type: DependencyType = DependencyType.REQUIRED
    override var reason: String = ""
    var side: Side = Side.BOTH

    override fun build() = NeoForgeDependencySpec(id, type, range, reason, side)
}
