package neoforge.manifest.mod

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.main.MainModBuilder
import neoforge.manifest.mod.standalone.StandaloneModBuilder
import org.gradle.api.Action
import org.gradle.api.GradleException
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Provider
import org.gradle.kotlin.dsl.newInstance
import javax.inject.Inject

abstract class NeoForgeModHandler @Inject constructor(private val spec: NeoForgeManifestSpec) {
    internal abstract val entries: ListProperty<NeoForgeModSpec>
    internal val mainMod: NeoForgeModBuilder = spec.objects.newInstance<MainModBuilder>(spec)

    internal val specs: Provider<List<NeoForgeModSpec>> = entries.map { built ->
        val duplicates = built.groupingBy { it.id }.eachCount().filterValues { it > 1 }.keys
        if (duplicates.isNotEmpty()) throw GradleException("Duplicate mod ids: ${duplicates.joinToString(", ")}")
        built
    }

    init {
        entries.add(spec.providers.provider { mainMod.build() })
        entries.addAll(spec.provides.map { ids -> ids.map { stub(it).build() } })
        entries.finalizeValueOnRead()
    }

    fun main(configure: Action<in NeoForgeModBuilder>) {
        configure.execute(mainMod)
    }

    fun mod(id: String, version: String, configure: Action<in NeoForgeModBuilder> = Action {}) {
        val builder = newBuilder(id, version)
        configure.execute(builder)
        entries.add(spec.providers.provider { builder.build() })
    }

    private fun stub(id: String) = newBuilder(id, PROVIDED_VERSION)

    private fun newBuilder(id: String, version: String): NeoForgeModBuilder {
        return spec.objects.newInstance<StandaloneModBuilder>(id, version)
    }

    private companion object {
        const val PROVIDED_VERSION = "0.0.0"
    }
}
