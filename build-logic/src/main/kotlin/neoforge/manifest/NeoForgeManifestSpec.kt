package neoforge.manifest

import manifest.ModManifestSpec
import model.ModData
import model.version.VersionEntry
import neoforge.manifest.mixin.NeoForgeMixinHandler
import neoforge.manifest.mod.NeoForgeModHandler
import org.gradle.api.Action
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.newInstance
import version.VersionRange
import version.VersionRangeParser
import javax.inject.Inject

abstract class NeoForgeManifestSpec @Inject constructor(modData: ModData) : ModManifestSpec(modData) {
    abstract val showAsResourcePack: Property<Boolean>
    abstract val showAsDataPack: Property<Boolean>

    internal abstract val loaderRange: Property<VersionRange>

    internal abstract val services: ListProperty<String>
    internal abstract val accessTransformers: ListProperty<String>

    internal val modHandler = objects.newInstance<NeoForgeModHandler>(this)
    internal val mixinHandler = objects.newInstance<NeoForgeMixinHandler>()

    init {
        loaderRange.convention(VersionRangeParser.parse(">=1")).finalizeValueOnRead()
        showAsResourcePack.convention(false).finalizeValueOnRead()
        showAsDataPack.convention(false).finalizeValueOnRead()

        services.finalizeValueOnRead()
        accessTransformers.finalizeValueOnRead()
    }

    fun loaderVersion(range: Provider<VersionRange>) = loaderRange.set(range)
    fun loaderVersion(range: String) = loaderVersion(VersionRangeParser.parse(range))
    fun loaderVersion(range: VersionRange) = loaderRange.set(range)
    fun loaderVersion(versionEntry: VersionEntry) = loaderVersion(versionEntry.requiredRange)

    fun service(name: Provider<String>) = services.add(name)
    fun services(vararg names: String) = services.addAll(*names)
    fun services(names: Iterable<String>) = services.addAll(names)
    fun services(names: Provider<out Iterable<String>>) = services.addAll(names)

    fun accessTransformer(path: Provider<String>) = accessTransformers.add(path)
    fun accessTransformers(vararg paths: String) = accessTransformers.addAll(*paths)
    fun accessTransformers(paths: Iterable<String>) = accessTransformers.addAll(paths)
    fun accessTransformers(paths: Provider<out Iterable<String>>) = accessTransformers.addAll(paths)

    fun mods(configure: Action<in NeoForgeModHandler>) = configure.execute(modHandler)

    fun mixins(configure: Action<in NeoForgeMixinHandler>) = configure.execute(mixinHandler)
}
