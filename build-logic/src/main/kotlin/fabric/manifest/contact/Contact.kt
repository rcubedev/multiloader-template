package fabric.manifest.contact

import org.gradle.api.Named
import org.gradle.api.provider.Property
import javax.inject.Inject

abstract class Contact @Inject constructor() : Named {
    internal abstract val value: Property<String>

    init {
        value.finalizeValueOnRead()
    }
}
