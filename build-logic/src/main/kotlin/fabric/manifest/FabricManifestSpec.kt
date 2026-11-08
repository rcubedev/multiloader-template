package fabric.manifest

import fabric.manifest.contact.ContactHandler
import fabric.manifest.entrypoint.EntrypointHandler
import fabric.manifest.mixin.FabricMixinHandler
import manifest.ModManifestSpec
import model.ModData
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

    fun mixins(configure: FabricMixinHandler.() -> Unit) { mixinHandler.configure() }

    fun entrypoints(configure: EntrypointHandler.() -> Unit) { entrypointHandler.configure() }

    fun contacts(configure: ContactHandler.() -> Unit) { contactHandler.configure() }
}
