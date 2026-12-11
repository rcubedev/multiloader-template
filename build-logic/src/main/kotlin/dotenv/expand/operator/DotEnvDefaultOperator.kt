package dotenv.expand.operator

internal class DotEnvDefaultOperator(
    override val token: String,
    private val emptyIsUnset: Boolean
) : DotEnvOperator {
    override fun apply(key: String, value: String?, argument: () -> String): String =
        if (value == null || (emptyIsUnset && value.isEmpty())) argument() else value
}
