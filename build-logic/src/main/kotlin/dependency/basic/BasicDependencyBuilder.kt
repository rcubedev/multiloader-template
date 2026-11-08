package dependency.basic

import dependency.DependencyBuilder
import model.dependency.DependencyType
import version.VersionRange

class BasicDependencyBuilder internal constructor(private val id: String, private val range: VersionRange) : DependencyBuilder<BasicDependencySpec> {
    override var type: DependencyType = DependencyType.REQUIRED
    override var reason: String = ""

    override fun build(): BasicDependencySpec = BasicDependencySpec(id, type, range, reason)
}
