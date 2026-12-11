package dotenv.parse

internal data class DotEnvValue(
    val value: String,
    val interpolate: Boolean
)
