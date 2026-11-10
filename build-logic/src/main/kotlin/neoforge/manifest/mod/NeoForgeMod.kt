package neoforge.manifest.mod

import manifest.ManifestDsl
import model.version.VersionEntry
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import version.VersionRangeParser

@ManifestDsl
interface NeoForgeMod {
    val id: String
    val version: Provider<String>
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

    val javaRange: Provider<VersionRange>
    val authors: Provider<List<String>>
    val contributors: Provider<List<String>>

    fun java(range: VersionRange)
    fun java(range: Provider<VersionRange>)
    fun java(range: String) = java(VersionRangeParser.parse(range))
    fun java(versionEntry: VersionEntry) = java(versionEntry.requiredRange)

    fun author(name: Provider<String>)
    fun authors(vararg names: String)
    fun authors(names: Iterable<String>)
    fun authors(names: Provider<out Iterable<String>>)

    fun contributor(name: Provider<String>)
    fun contributors(vararg names: String)
    fun contributors(names: Iterable<String>)
    fun contributors(names: Provider<out Iterable<String>>)
}
