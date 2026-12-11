package publish

import me.modmuss50.mpp.ReleaseType

internal object ReleaseTypes {

    fun fromVersion(version: String): ReleaseType {
        val suffix = version.substringAfter('-', "").lowercase()
        return when {
            suffix.startsWith("alpha") -> ReleaseType.ALPHA
            suffix.startsWith("beta") || suffix.startsWith("rc") -> ReleaseType.BETA
            else -> ReleaseType.STABLE
        }
    }
}
