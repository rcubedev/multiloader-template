package manifest.dependency.basic

import manifest.dependency.DependencySpec
import model.DepType

data class BasicDependencySpec(override val id: String, override val type: DepType,
                               override val range: String?, override val reason: String?) : DependencySpec
