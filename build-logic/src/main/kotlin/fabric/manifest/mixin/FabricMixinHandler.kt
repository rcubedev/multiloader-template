package fabric.manifest.mixin

import manifest.mixin.MixinHandler
import org.gradle.api.Action

class FabricMixinHandler internal constructor() : MixinHandler() {
    fun mixin(config: String, configure: Action<in FabricMixinBuilder>) =
        add(FabricMixinBuilder(config), configure)
}
