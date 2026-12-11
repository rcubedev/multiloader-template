package dotenv.expand.operator

internal interface DotEnvOperator {
    val token: String

    fun apply(key: String, value: String?, argument: () -> String): String
}
