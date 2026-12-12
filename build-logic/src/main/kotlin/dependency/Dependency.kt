package dependency

import manifest.ManifestDsl
import model.version.VersionEntry
import org.gradle.api.Named
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import version.VersionRange
import version.VersionRangeParser
import javax.inject.Inject

@ManifestDsl
abstract class Dependency @Inject constructor() : Named {
    abstract val reason: Property<String>
    abstract val embedded: Property<Boolean>
    abstract val version: Property<String>
    abstract val modrinthVersion: Property<String>
    abstract val modrinth: Property<String>
    abstract val curseforge: Property<String>

    internal abstract val range: Property<VersionRange>

    init {
        reason.convention("").finalizeValueOnRead()
        embedded.convention(false).finalizeValueOnRead()
        version.finalizeValueOnRead()
        modrinthVersion.convention(version).finalizeValueOnRead()
        modrinth.finalizeValueOnRead()
        curseforge.finalizeValueOnRead()
        range.convention(VersionRange.ANY).finalizeValueOnRead()
    }

    fun slug(name: String) {
        modrinth.set(name)
        curseforge.set(name)
    }

    fun range(range: VersionRange) { this.range.set(range) }
    fun range(range: Provider<VersionRange>) { this.range.set(range) }
    fun range(range: String) = range(VersionRangeParser.parse(range))
    fun range(versionEntry: VersionEntry) = range(versionEntry.requiredRange)
}
