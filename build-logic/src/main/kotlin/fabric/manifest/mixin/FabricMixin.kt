package fabric.manifest.mixin

import manifest.mixin.Mixin
import model.Side
import org.gradle.api.provider.Property
import javax.inject.Inject

abstract class FabricMixin @Inject constructor() : Mixin() {
    abstract val environment: Property<Side>

    init {
        environment.convention(Side.BOTH).finalizeValueOnRead()
    }
}
