package manifest.mixin

import manifest.ManifestDsl
import manifest.mixin.basic.BasicMixinSpec
import org.gradle.api.Action

@ManifestDsl
open class MixinHandler internal constructor() {
    internal val specs = mutableListOf<MixinSpec>()

    fun mixin(config: String) {
        specs += BasicMixinSpec(config)
    }

    protected fun <B : MixinBuilder<*>> add(builder: B, configure: Action<in B>) {
        configure.execute(builder)
        specs += builder.build()
    }
}
