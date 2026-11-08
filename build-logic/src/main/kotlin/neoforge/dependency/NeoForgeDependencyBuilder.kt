package neoforge.dependency

import dependency.DependencyBuilder
import model.dependency.DependencyType
import model.Side
import org.gradle.api.provider.Property
import version.VersionRange
import javax.inject.Inject

abstract class NeoForgeDependencyBuilder @Inject constructor(private val id: String, private val range: VersionRange,
                                                             private val type: DependencyType) : DependencyBuilder<NeoForgeDependencySpec> {
    abstract override val reason: Property<String>
    abstract val side: Property<Side>

    init {
        reason.convention("").finalizeValueOnRead()
        side.convention(Side.BOTH).finalizeValueOnRead()
    }

    override fun build() = NeoForgeDependencySpec(id, type, range, reason.get(), side.get())
}
