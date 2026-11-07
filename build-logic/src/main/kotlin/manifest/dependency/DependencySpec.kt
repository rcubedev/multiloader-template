package manifest.dependency

import model.dependency.DependencyType
import version.VersionRange

interface DependencySpec {
    val id: String
    val type: DependencyType
    val range: VersionRange
    val reason: String
}
