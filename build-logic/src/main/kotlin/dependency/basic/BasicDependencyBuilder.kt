package dependency.basic

import dependency.DependencyBuilder
import model.dependency.DependencyType
import org.gradle.api.provider.Property
import version.VersionRange
import javax.inject.Inject

abstract class BasicDependencyBuilder @Inject constructor(private val id: String, private val range: VersionRange,
                                                          private val type: DependencyType) : DependencyBuilder<BasicDependencySpec> {
    abstract override val reason: Property<String>
    abstract override val modrinth: Property<String>
    abstract override val curseforge: Property<String>

    init {
        reason.convention("").finalizeValueOnRead()
        modrinth.finalizeValueOnRead()
        curseforge.finalizeValueOnRead()
    }

    override fun build(): BasicDependencySpec = BasicDependencySpec(id, type, range, reason.get(), modrinth.orNull, curseforge.orNull)
}
