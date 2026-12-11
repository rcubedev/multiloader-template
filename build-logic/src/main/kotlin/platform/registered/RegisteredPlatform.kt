package platform.registered

import manifest.registered.RegisteredManifest
import org.gradle.api.Project
import org.gradle.api.provider.Provider
import org.gradle.jvm.tasks.Jar
import platform.Platform
import platform.PlatformSpec

class RegisteredPlatform<S : PlatformSpec> internal constructor(
    val platform: Platform<S>,
    val spec: S,
    val manifest: RegisteredManifest,
    private val project: Project
) {
    val jar: Provider<out Jar> get() = platform.jar(project)
}
