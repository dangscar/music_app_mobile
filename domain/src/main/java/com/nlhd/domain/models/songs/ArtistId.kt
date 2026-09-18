package com.nlhd.domain.models.songs

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import kotlinx.serialization.json.JsonDecoder
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonPrimitive

@Serializable(with = ArtistIdSerializer::class)
data class ArtistId(
    val _id: String,
    val avatar: String = "",
    val name: String = ""
)

object ArtistIdSerializer : KSerializer<ArtistId> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("ArtistId")

    override fun deserialize(decoder: Decoder): ArtistId {
        val input = decoder as? JsonDecoder ?: throw Exception("Expected JsonDecoder")
        val element = input.decodeJsonElement()
        
        return if (element is JsonPrimitive) {
            ArtistId(_id = element.content)
        } else {
            val jsonObject = element as JsonObject
            ArtistId(
                _id = jsonObject["_id"]?.jsonPrimitive?.content ?: "",
                avatar = jsonObject["avatar"]?.jsonPrimitive?.content ?: "",
                name = jsonObject["name"]?.jsonPrimitive?.content ?: ""
            )
        }
    }

    override fun serialize(encoder: Encoder, value: ArtistId) {
        // We usually don't need custom serialization for sending, but for completeness:
        encoder.encodeSerializableValue(ArtistId.serializer(), value)
    }
}
