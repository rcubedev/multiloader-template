package fabric.manifest.entrypoint

import manifest.ManifestDsl
import org.gradle.api.Named
import org.gradle.api.provider.Property
import javax.inject.Inject

@ManifestDsl
abstract class Entrypoint @Inject constructor() : Named {
    abstract val adapter: Property<String>

    init {
        adapter.finalizeValueOnRead()
    }
}
