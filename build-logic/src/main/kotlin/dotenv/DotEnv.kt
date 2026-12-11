package dotenv

import org.gradle.api.file.RegularFile
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderFactory
import javax.inject.Inject

abstract class DotEnv @Inject constructor(private val file: RegularFile) {

    @get:Inject
    protected abstract val providers: ProviderFactory

    fun provider(key: String): Provider<String> =
        providers.of(DotEnvValueSource::class.java) {
            parameters {
                file.set(this@DotEnv.file)
                this.key.set(key)
            }
        }

    operator fun get(key: String): Provider<String> = provider(key)

    fun boolean(key: String): Provider<Boolean> = provider(key).map(String::toBoolean)

    fun isTrue(key: String): Provider<Boolean> = boolean(key).orElse(false)
}
