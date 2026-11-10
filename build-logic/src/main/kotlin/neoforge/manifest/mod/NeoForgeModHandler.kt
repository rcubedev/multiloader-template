package neoforge.manifest.mod

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.main.MainMod
import neoforge.manifest.mod.provided.ProvidedMod
import neoforge.manifest.mod.standalone.StandaloneMod
import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.newInstance
import javax.inject.Inject

abstract class NeoForgeModHandler @Inject constructor(spec: NeoForgeManifestSpec) {
    @get:Inject
    protected abstract val objects: ObjectFactory

    internal val main: NeoForgeMod = objects.newInstance<MainMod>(spec)
    internal val mods: NamedDomainObjectContainer<StandaloneMod> = objects.domainObjectContainer(StandaloneMod::class.java)
    internal val provided: Provider<List<NeoForgeMod>> = spec.provides.map { ids -> ids.map { objects.newInstance<ProvidedMod>(it) } }

    fun main(configure: Action<in NeoForgeMod>) = configure.execute(main)

    @JvmOverloads
    fun mod(id: String, version: String, configure: Action<in NeoForgeMod> = Action {}) =
        mods.register(id) {
            this.version.set(version)
            configure.execute(this)
        }
}
