package neoforge.manifest.mod.main

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.NeoForgeMod
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import javax.inject.Inject

abstract class MainMod @Inject constructor(private val spec: NeoForgeManifestSpec) : NeoForgeMod {
    override val id: String get() = spec.id
    override val version: Property<String> get() = spec.version

    abstract override val namespace: Property<String>
    override val displayName: Property<String> get() = spec.name
    override val description: Property<String> get() = spec.description
    abstract override val credits: Property<String>
    override val logoFile: Property<String> get() = spec.icon
    abstract override val logoBlur: Property<Boolean>
    override val displayUrl: Property<String> get() = spec.homepage
    abstract override val modUrl: Property<String>
    abstract override val updateJsonUrl: Property<String>
    abstract override val enumExtensions: Property<String>
    abstract override val featureFlags: Property<String>

    override val javaRange: Provider<VersionRange> get() = spec.javaRange
    override val authors: Provider<List<String>> get() = spec.authors
    override val contributors: Provider<List<String>> get() = spec.contributors

    init {
        namespace.convention(id).finalizeValueOnRead()
        credits.finalizeValueOnRead()
        logoBlur.convention(false).finalizeValueOnRead()
        modUrl.finalizeValueOnRead()
        updateJsonUrl.finalizeValueOnRead()
        enumExtensions.finalizeValueOnRead()
        featureFlags.finalizeValueOnRead()
    }

    override fun java(range: VersionRange) = spec.java(range)
    override fun java(range: Provider<VersionRange>) = spec.java(range)

    override fun author(name: Provider<String>) = spec.author(name)
    override fun authors(vararg names: String) = spec.authors(*names)
    override fun authors(names: Iterable<String>) = spec.authors(names)
    override fun authors(names: Provider<out Iterable<String>>) = spec.authors(names)

    override fun contributor(name: Provider<String>) = spec.contributor(name)
    override fun contributors(vararg names: String) = spec.contributors(*names)
    override fun contributors(names: Iterable<String>) = spec.contributors(names)
    override fun contributors(names: Provider<out Iterable<String>>) = spec.contributors(names)
}
