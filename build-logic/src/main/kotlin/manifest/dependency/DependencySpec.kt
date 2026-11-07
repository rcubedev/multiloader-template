package manifest.dependency

import model.DepType

interface DependencySpec {
    val id: String
    val type: DepType
    val range: String? // todo(chng): currently null means use deps.<id>.supported_range, make a better way to mean this
    val reason: String?
}
