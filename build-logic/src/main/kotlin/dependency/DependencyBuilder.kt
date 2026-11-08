package dependency

import manifest.ManifestDsl
import org.gradle.api.provider.Property

@ManifestDsl
interface DependencyBuilder<out D : DependencySpec> {
    val reason: Property<String>

    fun build(): D
}
