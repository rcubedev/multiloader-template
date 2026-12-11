package fabric.plugin.settings

import fabric.plugin.VARIANT_CONTAINER_NAME
import fabric.plugin.variant.LoomCompatVariantSelectorContainer
import org.gradle.api.initialization.Settings
import org.gradle.kotlin.dsl.create
import org.gradle.kotlin.dsl.findByType

abstract class LoomCompatSettingsExtension(private val settings: Settings) {
    internal val variantContainer: LoomCompatVariantSelectorContainer = settings.gradle.extensions.findByType<LoomCompatVariantSelectorContainer>()
        ?: settings.gradle.extensions.create(VARIANT_CONTAINER_NAME)

    fun unobfuscated(selector: LoomCompatVariantSelectorContainer.LoomVariantSelector) {
        variantContainer.loomVariantSelector.set(selector)
    }
}
