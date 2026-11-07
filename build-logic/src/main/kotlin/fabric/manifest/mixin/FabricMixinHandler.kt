package fabric.manifest.mixin

import manifest.mixin.MixinHandler

class FabricMixinHandler internal constructor() : MixinHandler() {
    fun mixin(config: String, configure: FabricMixinBuilder.() -> Unit) =
        add(FabricMixinBuilder(config), configure)
}
