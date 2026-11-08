package fabric.manifest.contact

import manifest.ManifestDsl
import org.gradle.api.GradleException

@ManifestDsl
class ContactHandler internal constructor() {
    internal val entries = mutableMapOf<String, String>()

    fun entry(key: String, value: String) {
        if (key in SHARED_KEYS)
            throw GradleException("'$key' can't be set inside contact { }. Set it with `$key = \"...\"` directly.")

        entries[key] = value
    }

    fun email(value: String) = entry("email", value)

    fun irc(value: String) = entry("irc", value)

    fun discord(value: String) = entry("discord", value)

    private companion object {
        val SHARED_KEYS = setOf("homepage", "sources", "issues")
    }
}
