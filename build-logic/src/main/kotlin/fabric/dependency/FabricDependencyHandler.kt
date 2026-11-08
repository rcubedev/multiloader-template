package fabric.dependency

import dependency.DependencyHandler
import dependency.basic.BasicDependencyBuilder
import version.VersionRange

class FabricDependencyHandler internal constructor() : DependencyHandler<BasicDependencyBuilder>() {
    override fun builder(id: String, range: VersionRange) = BasicDependencyBuilder(id, range)
}
