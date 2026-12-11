package publish

import dotenv.DotEnv
import me.modmuss50.mpp.ReleaseType
import org.gradle.api.provider.Provider

internal object ReleaseTypes {

    fun provider(version: String, env: DotEnv): Provider<ReleaseType> {
        val fromVersion = fromVersion(version)

        return env.boolean("MOD_IS_RELEASE")
            .map { isRelease -> applyOverride(fromVersion, isRelease) }
            .orElse(fromVersion)
    }

    fun fromVersion(version: String): ReleaseType {
        val suffix = version.substringAfter('-', "").lowercase()
        return when {
            suffix.startsWith("alpha") -> ReleaseType.ALPHA
            suffix.startsWith("beta") || suffix.startsWith("rc") -> ReleaseType.BETA
            else -> ReleaseType.STABLE
        }
    }

    private fun applyOverride(versionType: ReleaseType, isRelease: Boolean): ReleaseType =
        when {
            isRelease -> ReleaseType.STABLE
            versionType == ReleaseType.STABLE -> ReleaseType.BETA
            else -> versionType
        }
}
