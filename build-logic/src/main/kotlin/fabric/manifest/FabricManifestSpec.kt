package fabric.manifest

import fabric.manifest.contact.ContactHandler
import fabric.manifest.dependency.FabricDependencyHandler
import fabric.manifest.entrypoint.EntrypointHandler
import fabric.manifest.mixin.FabricMixinHandler
import manifest.ModManifestSpec
import model.ModData
import javax.inject.Inject

abstract class FabricManifestSpec @Inject constructor(modData: ModData) : ModManifestSpec(modData) {
    var accessWidener: String? = null

    internal val mixinHandler = FabricMixinHandler()
    internal val dependencyHandler = FabricDependencyHandler()
    internal val entrypointHandler = EntrypointHandler()
    internal val contactHandler = ContactHandler()
    internal val provides = mutableListOf<String>()

    override fun provides(vararg ids: String) {
        provides.addAll(ids)
    }

    fun mixins(configure: FabricMixinHandler.() -> Unit) {
        mixinHandler.configure()
    }

    fun dependencies(configure: FabricDependencyHandler.() -> Unit) {
        dependencyHandler.configure()
    }

    fun entrypoints(configure: EntrypointHandler.() -> Unit) {
        entrypointHandler.configure()
    }

    fun contacts(configure: ContactHandler.() -> Unit) {
        contactHandler.configure()
    }
}
