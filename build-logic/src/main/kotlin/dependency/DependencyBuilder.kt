package dependency

import manifest.ManifestDsl
import org.gradle.api.provider.Property

@ManifestDsl
interface DependencyBuilder<out D : DependencySpec> {
    val reason: Property<String>
    val modrinth: Property<String>
    val curseforge: Property<String>

    fun slug(name: String) {
        modrinth.set(name)
        curseforge.set(name)
    }

    fun build(): D
}
