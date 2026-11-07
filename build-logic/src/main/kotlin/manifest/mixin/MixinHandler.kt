package manifest.mixin

import manifest.ManifestDsl
import manifest.mixin.basic.BasicMixinSpec

@ManifestDsl
open class MixinHandler internal constructor() {
    internal val specs = mutableListOf<MixinSpec>()

    fun mixin(config: String) {
        specs += BasicMixinSpec(config)
    }

    protected fun <B : MixinBuilder<*>> add(builder: B, configure: B.() -> Unit) {
        specs += builder.apply(configure).build()
    }
}
