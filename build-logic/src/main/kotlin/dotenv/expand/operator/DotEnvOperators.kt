package dotenv.expand.operator

internal object DotEnvOperators {
    val ALL: List<DotEnvOperator> = listOf(
        DotEnvDefaultOperator(":-", emptyIsUnset = true),
        DotEnvRequiredOperator(":?", emptyIsUnset = true),
        DotEnvDefaultOperator("-", emptyIsUnset = false),
        DotEnvRequiredOperator("?", emptyIsUnset = false),
    )
}
