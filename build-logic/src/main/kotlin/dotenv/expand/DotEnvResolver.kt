package dotenv.expand

import dotenv.parse.DotEnvValue

internal class DotEnvResolver(
    private val values: Map<String, DotEnvValue>,
    private val environment: (String) -> String?
) {
    private val resolving = linkedSetOf<String>()
    private val expander = DotEnvExpander(::lookup)

    fun resolve(key: String): String? = lookup(key)

    private fun lookup(key: String): String? =
        environment(key) ?: values[key]?.let { resolveEntry(key, it) }

    private fun resolveEntry(key: String, entry: DotEnvValue): String {
        check(resolving.add(key)) {
            "Circular dotenv reference: ${resolving.joinToString(" -> ")} -> $key"
        }
        try {
            return if (entry.interpolate) expander.expand(entry.value) else entry.value
        } finally {
            resolving.remove(key)
        }
    }
}
