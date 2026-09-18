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

@Serializable(with = AlbumIdSerializer::class)
data class AlbumId(
    val _id: String,
    val coverImage: String = "",
    val title: String = ""
)

object AlbumIdSerializer : KSerializer<AlbumId> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("AlbumId")

    override fun deserialize(decoder: Decoder): AlbumId {
        val input = decoder as? JsonDecoder ?: throw Exception("Expected JsonDecoder")
        val element = input.decodeJsonElement()
        
        return if (element is JsonPrimitive) {
            AlbumId(_id = element.content)
        } else {
            val jsonObject = element as JsonObject
            AlbumId(
                _id = jsonObject["_id"]?.jsonPrimitive?.content ?: "",
                coverImage = jsonObject["coverImage"]?.jsonPrimitive?.content ?: "",
                title = jsonObject["title"]?.jsonPrimitive?.content ?: ""
            )
        }
    }

    override fun serialize(encoder: Encoder, value: AlbumId) {
        encoder.encodeSerializableValue(AlbumId.serializer(), value)
    }
}
