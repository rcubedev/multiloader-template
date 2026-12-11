package fabric.plugin

internal const val EXTENSION_NAME: String = "loomx"

internal const val UNOBF_STATE_KEY: String = "$EXTENSION_NAME.unobfuscated"
internal const val REMAP_STATE_KEY: String = "$EXTENSION_NAME.obfuscated"

internal const val UNOBF_PLUGIN_KEY = "$EXTENSION_NAME.loom_unobf_plugin"
internal const val REMAP_PLUGIN_KEY = "$EXTENSION_NAME.loom_remap_plugin"

internal const val UNOBF_PLUGIN_DEFAULT = "net.fabricmc.fabric-loom"
internal const val REMAP_PLUGIN_DEFAULT = "net.fabricmc.fabric-loom-remap"

internal const val STONECUTTER_PLUGIN = "dev.kikugie.stonecutter"

internal const val VARIANT_CONTAINER_NAME: String = "LoomCompatVariantSelector"
internal const val ROOT_INFO_NAME: String = "LoomCompatRootInfo"
