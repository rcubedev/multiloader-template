package fabric.plugin.variant

import org.gradle.api.Project
import org.gradle.api.provider.Property
import java.io.Serializable

abstract class LoomCompatVariantSelectorContainer {
    abstract val loomVariantSelector: Property<LoomVariantSelector>

    fun interface LoomVariantSelector : Serializable {
        fun Project.isUnobfuscated(): Boolean
    }
}
