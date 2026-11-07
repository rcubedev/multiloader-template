package manifest.mixin

import manifest.ManifestDsl

@ManifestDsl
interface MixinBuilder<out M : MixinSpec> {
    fun build(): M
}
