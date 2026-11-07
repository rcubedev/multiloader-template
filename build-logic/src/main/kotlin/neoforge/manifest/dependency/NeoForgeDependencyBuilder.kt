package neoforge.manifest.dependency

import manifest.dependency.DependencyBuilder
import model.DepType
import model.Side

class NeoForgeDependencyBuilder(private val id: String) : DependencyBuilder<NeoForgeDependencySpec> {
    override var type: DepType = DepType.REQUIRED
    override var range: String? = null
    override var reason: String? = null
    var side: Side = Side.BOTH

    override fun build() = NeoForgeDependencySpec(id, type, range, reason, side)
}
