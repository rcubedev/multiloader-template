package model

fun interface MetadataGenerator {
    fun replacements(modData: ModData): Map<String, String>

    companion object {
        val MOD = MetadataGenerator { m ->
            mapOf(
                "id" to m.id,
                "name" to m.name,
                "version" to m.version,
                "description" to m.description,
                "group" to m.group,
            )
        }

        val JAVA = MetadataGenerator { m -> mapOf("java" to m.java.toString()) }

        val DEFAULT: MetadataGenerator = compose(MOD, JAVA)

        fun compose(vararg generators: MetadataGenerator) = MetadataGenerator { m ->
            buildMap { generators.forEach { putAll(it.replacements(m)) } }
        }
    }
}