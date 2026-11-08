package manifest

import manifest.registered.RegisteredManifest
import platform.PlatformSpec

interface ManifestGenerator<in S : PlatformSpec> {
    fun register(spec: S): RegisteredManifest

    companion object {
        internal const val CONVENTION_DIR = "generated/modManifest"
    }
}
