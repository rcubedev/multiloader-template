package fabric.manifest

import fabric.manifest.entrypoint.EntrypointSpec
import fabric.manifest.mixin.FabricMixinBuilder
import manifest.ModManifestSpec
import manifest.dependency.basic.BasicDependencyBuilder
import model.ModData
import javax.inject.Inject

abstract class FabricManifestSpec @Inject constructor(modData: ModData) : ModManifestSpec(modData) {
    var accessWidener: String? = null

    internal val entrypoints = mutableListOf<EntrypointSpec>()
    internal val contact = mutableMapOf<String, String>()

    fun entrypoint(type: String, value: String, adapter: String? = null) {
        entrypoints += EntrypointSpec(type, value, adapter)
    }

    fun mixin(config: String, configure: FabricMixinBuilder.() -> Unit) =
        addMixin(FabricMixinBuilder(config), configure)

    fun dependency(id: String, configure: BasicDependencyBuilder.() -> Unit) =
        addDependency(BasicDependencyBuilder(id), configure)

    fun contact(key: String, value: String) {
        contact[key] = value
    }
}
