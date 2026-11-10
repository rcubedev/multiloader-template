package fabric.manifest.mixin

import manifest.mixin.MixinHandler
import javax.inject.Inject

abstract class FabricMixinHandler @Inject constructor() : MixinHandler<FabricMixin>(FabricMixin::class.java)
