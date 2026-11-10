package neoforge.manifest.mod.standalone

import neoforge.manifest.mod.NeoForgeMod
import org.gradle.api.Named
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import version.VersionRange
import javax.inject.Inject

abstract class StandaloneMod @Inject constructor() : NeoForgeMod, Named {
    @get:Inject
    protected abstract val providers: ProviderFactory

    override val id: String get() = name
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

    internal abstract val javaRangeProp: Property<VersionRange>
    internal abstract val authorList: ListProperty<String>
    internal abstract val contributorList: ListProperty<String>

    override val javaRange: Provider<VersionRange> get() = javaRangeProp
    override val authors: Provider<List<String>> get() = authorList
    override val contributors: Provider<List<String>> get() = contributorList

    init {
        version.finalizeValueOnRead()
        namespace.convention(providers.provider { id }).finalizeValueOnRead()
        displayName.convention(providers.provider { id }).finalizeValueOnRead()
        description.finalizeValueOnRead()
        credits.finalizeValueOnRead()
        logoFile.finalizeValueOnRead()
        logoBlur.convention(false).finalizeValueOnRead()
        displayUrl.finalizeValueOnRead()
        modUrl.finalizeValueOnRead()
        updateJsonUrl.finalizeValueOnRead()
        enumExtensions.finalizeValueOnRead()
        featureFlags.finalizeValueOnRead()
        authorList.finalizeValueOnRead()
        contributorList.finalizeValueOnRead()
        javaRangeProp.finalizeValueOnRead()
    }

    override fun java(range: VersionRange) = javaRangeProp.set(range)
    override fun java(range: Provider<VersionRange>) = javaRangeProp.set(range)

    override fun author(name: Provider<String>) = authorList.add(name)
    override fun authors(vararg names: String) = authorList.addAll(*names)
    override fun authors(names: Iterable<String>) = authorList.addAll(names)
    override fun authors(names: Provider<out Iterable<String>>) = authorList.addAll(names)

    override fun contributor(name: Provider<String>) = contributorList.add(name)
    override fun contributors(vararg names: String) = contributorList.addAll(*names)
    override fun contributors(names: Iterable<String>) = contributorList.addAll(names)
    override fun contributors(names: Provider<out Iterable<String>>) = contributorList.addAll(names)
}
