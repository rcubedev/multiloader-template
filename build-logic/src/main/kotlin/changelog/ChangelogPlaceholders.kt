package changelog

import model.ModData

internal object ChangelogPlaceholders {
    private val VALUES: Map<String, (ModData) -> String> = mapOf(
        "ModVersion" to ModData::version,
        "MinecraftVersion" to ModData::mc
    )

    fun forMod(modData: ModData): Map<String, String> =
        VALUES.entries.associate { (name, value) -> token(name) to value(modData) }

    fun apply(text: String, values: Map<String, String>): String =
        values.entries.fold(text) { result, (token, value) -> result.replace(token, value) }

    private fun token(name: String) = "[$name]()"
}
