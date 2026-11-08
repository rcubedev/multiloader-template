package neoforge.manifest.mod.standalone

import neoforge.manifest.mod.ModSpec
import neoforge.manifest.mod.NeoForgeModBuilder
import neoforge.manifest.mod.creditsOf
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import javax.inject.Inject

abstract class StandaloneModBuilder @Inject constructor(override val id: String, override val version: String) : NeoForgeModBuilder {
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

    internal abstract val javaRange: Property<VersionRange>
    internal abstract val authors: ListProperty<String>
    internal abstract val contributors: ListProperty<String>

    init {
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

        javaRange.finalizeValueOnRead()
        authors.finalizeValueOnRead()
        contributors.finalizeValueOnRead()
    }

    override fun build() = ModSpec(
        id = id,
        namespace = namespace.get(),
        version = version,
        displayName = displayName.get(),
        description = description.orNull,
        logoFile = logoFile.orNull,
        logoBlur = logoBlur.get(),
        updateJsonUrl = updateJsonUrl.orNull,
        modUrl = modUrl.orNull,
        credits = creditsOf(credits.orNull, contributors.get()),
        authors = authors.get().joinToString(", ").ifEmpty { "Unknown" },
        displayUrl = displayUrl.orNull,
        enumExtensions = enumExtensions.orNull,
        javaRange = javaRange.orNull,
        featureFlags = featureFlags.orNull
    )

    override fun java(range: VersionRange): NeoForgeModBuilder = apply { javaRange.set(range) }

    override fun author(name: Provider<String>): NeoForgeModBuilder = apply { authors.add(name) }
    override fun authors(vararg names: String): NeoForgeModBuilder = apply { authors.addAll(*names) }
    override fun authors(names: Iterable<String>): NeoForgeModBuilder = apply { authors.addAll(names) }
    override fun authors(names: Provider<out Iterable<String>>): NeoForgeModBuilder = apply { authors.addAll(names) }

    override fun contributor(name: Provider<String>): NeoForgeModBuilder = apply { contributors.add(name) }
    override fun contributors(vararg names: String): NeoForgeModBuilder = apply { contributors.addAll(*names) }
    override fun contributors(names: Iterable<String>): NeoForgeModBuilder = apply { contributors.addAll(names) }
    override fun contributors(names: Provider<out Iterable<String>>): NeoForgeModBuilder = apply { contributors.addAll(names) }
}
