package fabric.manifest

import fabric.manifest.contact.ContactHandler
import fabric.manifest.entrypoint.EntrypointHandler
import fabric.manifest.mixin.FabricMixinHandler
import manifest.ModManifestSpec
import model.ModData
import org.gradle.api.Action
import org.gradle.api.provider.Property
import javax.inject.Inject

abstract class FabricManifestSpec @Inject constructor(modData: ModData) : ModManifestSpec(modData) {
    abstract val accessWidener: Property<String>

    internal val mixinHandler = FabricMixinHandler()
    internal val entrypointHandler = EntrypointHandler()
    internal val contactHandler = ContactHandler()

    init {
        accessWidener.finalizeValueOnRead()
    }

    fun mixins(configure: Action<in FabricMixinHandler>) { configure.execute(mixinHandler) }

    fun entrypoints(configure: Action<in EntrypointHandler>) { configure.execute(entrypointHandler) }

    fun contacts(configure: Action<in ContactHandler>) { configure.execute(contactHandler) }
}
