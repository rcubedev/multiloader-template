package dotenv.expand.operator

internal class DotEnvRequiredOperator(
    override val token: String,
    private val emptyIsUnset: Boolean
) : DotEnvOperator {

    override fun apply(key: String, value: String?, argument: () -> String): String =
        if (value == null || (emptyIsUnset && value.isEmpty()))
            error(argument().ifEmpty { "Required dotenv variable '$key' is missing" })
        else value
}
