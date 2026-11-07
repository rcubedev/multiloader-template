package neoforge.manifest.mod

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.main.MainModBuilder
import neoforge.manifest.mod.standalone.StandaloneModBuilder
import org.gradle.api.GradleException

class NeoForgeModHandler internal constructor(spec: NeoForgeManifestSpec) {
    internal val mainMod: NeoForgeModBuilder = MainModBuilder(spec)
    internal val specs = mutableListOf(mainMod.build())

    fun main(configure: NeoForgeModBuilder.() -> Unit) {
        mainMod.configure()
    }

    fun mod(id: String, version: String, configure: NeoForgeModBuilder.() -> Unit = {}) {
        if (specs.any { it.id == id }) throw GradleException("Mod '$id' is already registered")
        specs += StandaloneModBuilder(id, version).apply(configure).build()
    }

    internal fun provide(vararg ids: String) {
        ids.forEach { mod(it, "0.0.0") }
    }
}
