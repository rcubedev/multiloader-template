package neoforge.manifest.mixin

import manifest.mixin.Mixin
import manifest.mixin.MixinHandler
import javax.inject.Inject

abstract class NeoForgeMixinHandler @Inject constructor() : MixinHandler<Mixin>(Mixin::class.java)
