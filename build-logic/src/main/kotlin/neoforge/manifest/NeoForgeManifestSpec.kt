package neoforge.manifest

import manifest.ModManifestSpec
import model.ModData
import neoforge.manifest.dependency.NeoForgeDependencyBuilder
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

    fun dependency(id: String, configure: NeoForgeDependencyBuilder.() -> Unit) =
        addDependency(NeoForgeDependencyBuilder(id), configure)
}
