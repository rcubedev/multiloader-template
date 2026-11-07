package fabric.manifest

import dev.kikugie.semver.data.SemanticVersion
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
import version.SemverRange

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class FabricManifest(
    @EncodeDefault
    val schemaVersion: Int = 1,
    val id: String,
    //@Serializable(with = SemanticVersionSerializer::class)
    val version: String,
    val name: String,
    val description: String,
    val license: String,
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val icon: String = "",
    @Serializable(with = FabricSideSerializer::class)
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val environment: Side = Side.BOTH,
    val entrypoints: Map<String, List<Entrypoint>> = emptyMap(),
    val mixins: List<Mixin> = emptyList(),
    @EncodeDefault(EncodeDefault.Mode.NEVER)
    val accessWidener: String = "",
    val authors: List<String> = emptyList(),
    val contributors: List<String> = emptyList(),
    val contact: Map<String, String> = emptyMap(),
    val provides: List<String> = emptyList(),
    val depends: Map<String, SerializableSemVerRange> = emptyMap(),
    val recommends: Map<String, SerializableSemVerRange> = emptyMap(),
    val suggests: Map<String, SerializableSemVerRange> = emptyMap(),
    val breaks: Map<String, SerializableSemVerRange> = emptyMap(),
    val conflicts: Map<String, SerializableSemVerRange> = emptyMap()
) {
    @Serializable
    data class Entrypoint(
        val value: String,
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val adapter: String? = null
    )

    @Serializable
    data class Mixin(
        val config: String,
        @Serializable(with = FabricSideSerializer::class)
        @EncodeDefault(EncodeDefault.Mode.NEVER)
        val environment: Side = Side.BOTH
    )
}

// in here as is temporary until proper serialization support added
object SemanticVersionSerializer : KSerializer<SemanticVersion> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("SemanticVersionSerializer", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: SemanticVersion) {
        encoder.encodeString(value.toString())
    }

    override fun deserialize(decoder: Decoder): SemanticVersion = SemanticVersion.parse(decoder.decodeString())
}

typealias SerializableSemVerRange = @Serializable(with = SemVerRangeSerializer::class) SemverRange
object SemVerRangeSerializer : KSerializer<SemverRange> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("SemverRangeSerializer", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: SemverRange) {
        encoder.encodeString(value.value)
    }

    override fun deserialize(decoder: Decoder): SemverRange {
        error("Deserializing is not supported")
    }
}

object FabricSideSerializer : KSerializer<Side> {
    private val toFabric = mapOf(
        Side.BOTH to "*",
        Side.CLIENT to "client",
        Side.SERVER to "server",
    )
    private val fromFabric = toFabric.entries.associate { (side, name) -> name to side }

    init { require(toFabric.keys == Side.entries.toSet()) { "FabricSideSerializer is missing a Side mapping" } }

    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor("FabricSideSerializer", PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: Side) {
        encoder.encodeString(toFabric.getValue(value))
    }

    override fun deserialize(decoder: Decoder): Side {
        val raw = decoder.decodeString()
        return fromFabric[raw] ?: error("Unknown environment: '$raw'. Supported: ${fromFabric.keys}")
    }
}
