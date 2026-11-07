package manifest.dependency.basic

import manifest.dependency.DependencySpec
import model.dependency.DependencyType
import version.VersionRange

data class BasicDependencySpec(override val id: String, override val type: DependencyType,
                               override val range: VersionRange, override val reason: String) : DependencySpec
