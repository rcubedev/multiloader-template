package platform.registered

import manifest.registered.RegisteredManifest
import platform.Platform
import platform.PlatformSpec

class RegisteredPlatform<S : PlatformSpec> internal constructor(
    val platform: Platform<S>,
    val spec: S,
    val manifest: RegisteredManifest
)
