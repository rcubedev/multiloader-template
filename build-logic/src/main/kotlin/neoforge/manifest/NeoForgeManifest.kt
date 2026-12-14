package neoforge.manifest

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import model.Side
import neoforge.dependency.Ordering
import version.MavenVersionRange
import version.VersionRangeParser

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class NeoForgeManifest(
    @EncodeDefault
    val modLoader: String = "javafml",
    @Serializable(with = MavenVersionRangeSerializer::class)
    @EncodeDefault
    val loaderVersion: MavenVersionRange = VersionRangeParser.parse(">=1").toMaven(),
    val license: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val showAsResourcePack: Boolean = false,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val showAsDataPack: Boolean = false,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val services: List<String> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val issueTrackerURL: String = "",

    val mods: List<Mod>,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val features: Map<String, Features> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val dependencies: Map<String, List<Dependency>> = emptyMap(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val mixins: List<Mixin> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val accessTransformers: List<AccessTransformer> = emptyList(),
) {

    @Serializable
    data class Mod(
        val modId: String,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val namespace: String = modId,
        val version: String,
        val displayName: String,
        val description: String,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val logoFile: String = "",
        @EncodeDefault
        val logoBlur: Boolean = false,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val updateJsonURL: String = "",
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val modURL: String = "",
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val displayURL: String = "",
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val credits: String = "",
        val authors: String,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val enumExtensions: String = "",
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val featureFlags: String = ""
    )

    @Serializable
    data class Features(
        @Serializable(with = MavenVersionRangeSerializer::class)
        val javaVersion: MavenVersionRange
    )

    @Serializable
    data class Dependency(
        val modId: String,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val type: String = "required",
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val reason: String = "",
        @Serializable(with = MavenVersionRangeSerializer::class)
        val versionRange: MavenVersionRange,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val side: Side = Side.BOTH,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val ordering: Ordering = Ordering.NONE
    )

    @Serializable
    data class Mixin(val config: String)

    @Serializable
    data class AccessTransformer(val file: String)
}

// in here as is temporary until proper serialization support added
object MavenVersionRangeSerializer : KSerializer<MavenVersionRange> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("MavenVersionRange", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: MavenVersionRange) {
        encoder.encodeString(value.value)
    }

    override fun deserialize(decoder: Decoder): MavenVersionRange {
        error("Deserializing is not supported")
    }
}
