package neoforge.dependency

import dependency.Dependency
import model.Side
import org.gradle.api.provider.Property
import javax.inject.Inject

abstract class NeoForgeDependency @Inject constructor() : Dependency() {
    abstract val side: Property<Side>
    abstract val ordering: Property<Ordering>

    init {
        side.convention(Side.BOTH).finalizeValueOnRead()
        ordering.convention(Ordering.NONE).finalizeValueOnRead()
    }
}
