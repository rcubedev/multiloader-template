package changelog

import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

abstract class ChangelogReader {
    @get:Inject
    protected abstract val providers: ProviderFactory

    fun read(file: RegularFile, placeholders: Provider<Map<String, String>>): Provider<String> =
        providers.fileContents(file).asText
            .zip(placeholders) { text, values ->
                ChangelogPlaceholders.apply(ChangelogSection.extract(text), values)
            }.orElse("")
}
