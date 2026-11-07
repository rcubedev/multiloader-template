package manifest.dependency

import manifest.ManifestDsl
import model.DepType

@ManifestDsl
interface DependencyBuilder<out D : DependencySpec> {
    var type: DepType
    var range: String?
    var reason: String?

    fun build(): D
}
