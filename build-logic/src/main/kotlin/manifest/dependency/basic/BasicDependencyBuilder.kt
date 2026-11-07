package manifest.dependency.basic

import manifest.dependency.DependencyBuilder
import model.DepType

class BasicDependencyBuilder(private val id: String) : DependencyBuilder<BasicDependencySpec> {
    override var type: DepType = DepType.REQUIRED
    override var range: String? = null
    override var reason: String? = null

    override fun build(): BasicDependencySpec = BasicDependencySpec(id, type, range, reason)
}
