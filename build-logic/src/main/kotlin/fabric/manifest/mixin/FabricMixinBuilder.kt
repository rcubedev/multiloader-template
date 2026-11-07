package fabric.manifest.mixin

import manifest.mixin.MixinBuilder
import model.Side

class FabricMixinBuilder(private val config: String) : MixinBuilder<FabricMixinSpec> {
    var environment: Side = Side.BOTH

    override fun build() = FabricMixinSpec(config, environment)
}
