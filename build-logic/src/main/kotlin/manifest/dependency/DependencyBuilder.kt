package manifest.dependency

import manifest.ManifestDsl
import model.dependency.DependencyType

@ManifestDsl
interface DependencyBuilder<out D : DependencySpec> {
    var type: DependencyType
    var reason: String

    fun build(): D
}
