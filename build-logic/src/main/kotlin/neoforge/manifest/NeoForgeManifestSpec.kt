package neoforge.manifest

import manifest.ModManifestSpec
import manifest.mixin.MixinHandler
import model.ModData
import neoforge.manifest.dependency.NeoForgeDependencyHandler
import neoforge.manifest.mod.NeoForgeModHandler
import javax.inject.Inject

abstract class NeoForgeManifestSpec @Inject constructor(modData: ModData) : ModManifestSpec(modData) {
    var loaderVersion: String = ">=1"
    var logoBlur: Boolean = false
    var updateJsonUrl: String? = null
    var credits: String? = null
    var enumExtensions: String? = null
    var featureFlags: String? = null
    var showAsResourcePack: Boolean = false
    var showAsDataPack: Boolean = false
    var services: List<String> = emptyList()
    var accessTransformers: List<String> = emptyList()

    internal val modHandler = NeoForgeModHandler(this)
    internal val mixinHandler = MixinHandler()
    internal val dependencyHandler = NeoForgeDependencyHandler()

    override fun provides(vararg ids: String) = modHandler.provide(*ids)

    fun mods(configure: NeoForgeModHandler.() -> Unit) {
        modHandler.configure()
    }

    fun mixins(configure: MixinHandler.() -> Unit) {
        mixinHandler.configure()
    }

    fun dependencies(configure: NeoForgeDependencyHandler.() -> Unit) {
        dependencyHandler.configure()
    }
}
