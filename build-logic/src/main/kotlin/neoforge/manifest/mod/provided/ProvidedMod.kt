package neoforge.manifest.mod.provided

import neoforge.manifest.mod.NeoForgeMod
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import javax.inject.Inject

abstract class ProvidedMod @Inject constructor(override val id: String) : NeoForgeMod {
    abstract override val version: Property<String>
    abstract override val namespace: Property<String>
    abstract override val displayName: Property<String>
    abstract override val description: Property<String>
    abstract override val credits: Property<String>
    abstract override val logoFile: Property<String>
    abstract override val logoBlur: Property<Boolean>
    abstract override val displayUrl: Property<String>
    abstract override val modUrl: Property<String>
    abstract override val updateJsonUrl: Property<String>
    abstract override val enumExtensions: Property<String>
    abstract override val featureFlags: Property<String>

    abstract override val javaRange: Property<VersionRange>
    abstract override val authors: ListProperty<String>
    abstract override val contributors: ListProperty<String>

    init {
        version.convention(PROVIDED_VERSION).finalizeValueOnRead()
        namespace.convention(id).finalizeValueOnRead()
        displayName.convention(id).finalizeValueOnRead()
        description.finalizeValueOnRead()
        credits.finalizeValueOnRead()
        logoFile.finalizeValueOnRead()
        logoBlur.convention(false).finalizeValueOnRead()
        displayUrl.finalizeValueOnRead()
        modUrl.finalizeValueOnRead()
        updateJsonUrl.finalizeValueOnRead()
        enumExtensions.finalizeValueOnRead()
        featureFlags.finalizeValueOnRead()
    }

    override fun java(range: VersionRange) = unsupported()
    override fun java(range: Provider<VersionRange>) = unsupported()

    override fun author(name: Provider<String>) = unsupported()
    override fun authors(vararg names: String) = unsupported()
    override fun authors(names: Iterable<String>) = unsupported()
    override fun authors(names: Provider<out Iterable<String>>) = unsupported()

    override fun contributor(name: Provider<String>) = unsupported()
    override fun contributors(vararg names: String) = unsupported()
    override fun contributors(names: Iterable<String>) = unsupported()
    override fun contributors(names: Provider<out Iterable<String>>) = unsupported()

    private fun unsupported(): Nothing = throw UnsupportedOperationException("Provided mod '$id' can't be configured")

    private companion object {
        const val PROVIDED_VERSION = "0.0.0"
    }
}
