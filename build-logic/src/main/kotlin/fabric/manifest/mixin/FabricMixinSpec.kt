package fabric.manifest.mixin

import manifest.mixin.MixinSpec
import model.Side

data class FabricMixinSpec(override val config: String, val environment: Side) : MixinSpec
