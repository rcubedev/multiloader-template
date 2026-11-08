package fabric.dependency

import dependency.DependencyHandler
import dependency.basic.BasicDependencyBuilder
import model.dependency.DependencyType
import org.gradle.kotlin.dsl.newInstance
import version.VersionRange
import javax.inject.Inject

abstract class FabricDependencyHandler @Inject constructor() : DependencyHandler<BasicDependencyBuilder>() {
    override fun builder(id: String, range: VersionRange, type: DependencyType) =
        objects.newInstance<BasicDependencyBuilder>(id, range, type)
}
