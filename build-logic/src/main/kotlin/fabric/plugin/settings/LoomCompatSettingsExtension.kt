package fabric.plugin.settings

import fabric.plugin.variant.LoomCompatVariantSelectorContainer
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.findByType

abstract class LoomCompatSettingsExtension(private val settings: Settings) {
    private val variantContainer: LoomCompatVariantSelectorContainer = settings.gradle.extensions.findByType<LoomCompatVariantSelectorContainer>()
        ?: settings.gradle.extensions.create("LoomCompatVariantSelector")

    fun unobfuscated(selector: LoomCompatVariantSelectorContainer.LoomVariantSelector) {
        variantContainer.loomVariantSelector.set(selector)
    }
}
