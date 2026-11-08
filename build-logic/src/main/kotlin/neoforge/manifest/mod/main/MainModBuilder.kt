package neoforge.manifest.mod.main

import neoforge.manifest.NeoForgeManifestSpec
import neoforge.manifest.mod.NeoForgeModBuilder
import neoforge.manifest.mod.creditsOf
import neoforge.manifest.mod.ModSpec
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import javax.inject.Inject

abstract class MainModBuilder @Inject constructor(private val spec: NeoForgeManifestSpec) : NeoForgeModBuilder {
    override val id: String by spec::id
    override val version: String get() = spec.version.get()

    abstract override val namespace: Property<String>
    override val displayName: Property<String> by spec::name
    override val description: Property<String> by spec::description

    abstract override val credits: Property<String>

    override val logoFile: Property<String> by spec::icon
    abstract override val logoBlur: Property<Boolean>

    override val displayUrl: Property<String> by spec::homepage
    abstract override val modUrl: Property<String>
    abstract override val updateJsonUrl: Property<String>

    abstract override val enumExtensions: Property<String>
    abstract override val featureFlags: Property<String>

    init {
        namespace.convention(id).finalizeValueOnRead()

        credits.finalizeValueOnRead()

        logoBlur.convention(false).finalizeValueOnRead()

        modUrl.finalizeValueOnRead()
        updateJsonUrl.finalizeValueOnRead()

        enumExtensions.finalizeValueOnRead()
        featureFlags.finalizeValueOnRead()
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
        credits = creditsOf(credits.orNull, spec.contributors.get()),
        authors = spec.authors.get().joinToString(", ").ifEmpty { "Unknown" },
        displayUrl = displayUrl.orNull,
        enumExtensions = enumExtensions.orNull,
        javaRange = spec.javaRange.orNull,
        featureFlags = featureFlags.orNull
    )

    override fun java(range: VersionRange): NeoForgeModBuilder = apply { spec.java(range) }

    override fun author(name: Provider<String>): NeoForgeModBuilder = apply { spec.author(name) }
    override fun authors(vararg names: String): NeoForgeModBuilder = apply { spec.authors(*names) }
    override fun authors(names: Iterable<String>): NeoForgeModBuilder = apply { spec.authors(names) }
    override fun authors(names: Provider<out Iterable<String>>): NeoForgeModBuilder = apply { spec.authors(names) }

    override fun contributor(name: Provider<String>): NeoForgeModBuilder = apply { spec.contributor(name) }
    override fun contributors(vararg names: String): NeoForgeModBuilder = apply { spec.contributors(*names) }
    override fun contributors(names: Iterable<String>): NeoForgeModBuilder = apply { spec.contributors(names) }
    override fun contributors(names: Provider<out Iterable<String>>): NeoForgeModBuilder = apply { spec.contributors(names) }
}
