package fabric.manifest.entrypoint

import manifest.ManifestDsl

@ManifestDsl
class EntrypointHandler internal constructor() {
    internal val specs = mutableListOf<EntrypointSpec>()

    fun entrypoint(type: String, value: String, adapter: String? = null) {
        specs += EntrypointSpec(type, value, adapter)
    }

    fun main(value: String, adapter: String? = null) = entrypoint("main", value, adapter)

    fun client(value: String, adapter: String? = null) = entrypoint("client", value, adapter)

    fun server(value: String, adapter: String? = null) = entrypoint("server", value, adapter)
}
