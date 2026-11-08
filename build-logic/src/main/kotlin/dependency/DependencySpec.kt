package dependency

import model.dependency.DependencyType
import version.VersionRange

interface DependencySpec {
    val id: String
    val type: DependencyType
    val range: VersionRange
    val reason: String
    val modrinth: String?
    val curseforge: String?
}
