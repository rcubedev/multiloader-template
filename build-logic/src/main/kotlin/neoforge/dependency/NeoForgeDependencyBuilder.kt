package neoforge.dependency

import dependency.DependencyBuilder
import model.dependency.DependencyType
import model.Side
import version.VersionRange

class NeoForgeDependencyBuilder internal constructor(private val id: String, private val range: VersionRange) : DependencyBuilder<NeoForgeDependencySpec> {
    override var type: DependencyType = DependencyType.REQUIRED
    override var reason: String = ""
    var side: Side = Side.BOTH

    override fun build() = NeoForgeDependencySpec(id, type, range, reason, side)
}
