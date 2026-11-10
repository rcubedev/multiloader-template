package manifest

import model.ModData
import model.Side
import model.version.VersionEntry
import org.gradle.api.GradleException
import org.gradle.api.model.ObjectFactory
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import version.VersionRange
import version.VersionRangeParser
import javax.inject.Inject

@ManifestDsl
abstract class ModManifestSpec(modData: ModData) {
    val id: String = modData.id
    abstract val name: Property<String>
    abstract val version: Property<String>
    abstract val description: Property<String>
    abstract val license: Property<String>
    abstract val environment: Property<Side>
    abstract val icon: Property<String>

    abstract val homepage: Property<String>
    abstract val sources: Property<String>
    abstract val issues: Property<String>

    internal abstract val javaRange: Property<VersionRange>
    internal abstract val authors: ListProperty<String>
    internal abstract val contributors: ListProperty<String>
    internal abstract val provides: ListProperty<String>

    @get:Inject
    internal abstract val objects: ObjectFactory

    @get:Inject
    internal abstract val providers: ProviderFactory

    init {
        name.convention(modData.name).finalizeValueOnRead()
        version.convention(modData.version).finalizeValueOnRead()
        description.convention(modData.description).finalizeValueOnRead()
        license.convention(modData.license).finalizeValueOnRead()
        environment.convention(modData.environment).finalizeValueOnRead()
        icon.finalizeValueOnRead()

        homepage.finalizeValueOnRead()
        sources.convention(modData.github).finalizeValueOnRead()
        issues.convention(modData.issues).finalizeValueOnRead()

        javaRange.finalizeValueOnRead()
        authors.apply { set(modData.authors) }.finalizeValueOnRead()
        contributors.apply { set(modData.contributors) }.finalizeValueOnRead()
        provides.finalizeValueOnRead()
    }

    fun java(range: Provider<VersionRange>) = javaRange.set(range)
    fun java(range: String) = java(VersionRangeParser.parse(range))
    fun java(range: VersionRange) = javaRange.set(range)
    fun java(versionEntry: VersionEntry) = java(versionEntry.requiredRange)

    fun author(name: Provider<String>) = authors.add(name)
    fun authors(vararg names: String) = authors.addAll(*names)
    fun authors(names: Iterable<String>) = authors.addAll(names)
    fun authors(names: Provider<out Iterable<String>>) = authors.addAll(names)

    fun contributor(name: Provider<String>) = contributors.add(name)
    fun contributors(vararg names: String) = contributors.addAll(*names)
    fun contributors(names: Iterable<String>) = contributors.addAll(names)
    fun contributors(names: Provider<out Iterable<String>>) = contributors.addAll(names)

    fun provide(id: Provider<String>) = provides.add(id)
    fun provides(vararg ids: String) = provides.addAll(*ids)
    fun provides(ids: Iterable<String>) = provides.addAll(ids)
    fun provides(ids: Provider<out Iterable<String>>) = provides.addAll(ids)

    internal fun validate() {
        if (authors.get().isEmpty()) {
            throw GradleException("No authors set. Set mod.authors in properties or call authors(...)")
        }
    }
}
