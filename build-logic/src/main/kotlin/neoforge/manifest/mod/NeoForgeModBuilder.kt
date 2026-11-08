package neoforge.manifest.mod

import manifest.ManifestDsl
import model.version.VersionEntry
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange

@ManifestDsl
interface NeoForgeModBuilder {
    val id: String
    val version: String
    val namespace: Property<String>
    val displayName: Property<String>
    val description: Property<String>
    val credits: Property<String>
    val logoFile: Property<String>
    val logoBlur: Property<Boolean>
    val displayUrl: Property<String>
    val modUrl: Property<String>
    val updateJsonUrl: Property<String>
    val enumExtensions: Property<String>
    val featureFlags: Property<String>

    fun build(): NeoForgeModSpec

    fun java(versionEntry: VersionEntry): NeoForgeModBuilder = apply { java(versionEntry.requiredRange) }
    fun java(range: VersionRange): NeoForgeModBuilder

    fun author(name: Provider<String>): NeoForgeModBuilder
    fun authors(vararg names: String): NeoForgeModBuilder
    fun authors(names: Iterable<String>): NeoForgeModBuilder
    fun authors(names: Provider<out Iterable<String>>): NeoForgeModBuilder

    fun contributor(name: Provider<String>): NeoForgeModBuilder
    fun contributors(vararg names: String): NeoForgeModBuilder
    fun contributors(names: Iterable<String>): NeoForgeModBuilder
    fun contributors(names: Provider<out Iterable<String>>): NeoForgeModBuilder
}
