package dotenv

import dotenv.expand.DotEnvResolver
import dotenv.parse.DotEnvParser
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.ValueSource
import org.gradle.api.provider.ValueSourceParameters

abstract class DotEnvValueSource : ValueSource<String, DotEnvValueSource.Parameters> {
    interface Parameters : ValueSourceParameters {
        val file: RegularFileProperty
        val key: Property<String>
    }

    override fun obtain(): String? {
        val file = parameters.file.get().asFile
        val values = if (file.isFile) DotEnvParser.parse(file.readText()) else emptyMap()
        return DotEnvResolver(values, System::getenv).resolve(parameters.key.get())
    }
}
