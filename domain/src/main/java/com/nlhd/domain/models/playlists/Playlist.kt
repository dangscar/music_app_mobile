package com.nlhd.domain.models.playlists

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

@Serializable
data class PlaylistResponse(
    val success: Boolean,
    val playlists: List<Playlist>,
    val pagination: Pagination
)

@Serializable
data class Playlist(
    val _id: String,
    val userId: UserMinimal,
    val name: String,
    val description: String,
    val coverImage: String,
    val isPublic: Boolean,
    val createdAt: String,
    val updatedAt: String
)

@Serializable(with = UserMinimalSerializer::class)
data class UserMinimal(
    val _id: String,
    val username: String = "",
    val email: String = "",
    val avatar: String = ""
)

object UserMinimalSerializer : KSerializer<UserMinimal> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("UserMinimal")

    override fun deserialize(decoder: Decoder): UserMinimal {
        val input = decoder as? JsonDecoder ?: throw Exception("Expected JsonDecoder")
        val element = input.decodeJsonElement()

        return if (element is JsonPrimitive) {
            UserMinimal(_id = element.content)
        } else {
            val jsonObject = element as JsonObject
            UserMinimal(
                _id = jsonObject["_id"]?.jsonPrimitive?.content ?: "",
                username = jsonObject["username"]?.jsonPrimitive?.content ?: "",
                email = jsonObject["email"]?.jsonPrimitive?.content ?: "",
                avatar = jsonObject["avatar"]?.jsonPrimitive?.content ?: ""
            )
        }
    }

    override fun serialize(encoder: Encoder, value: UserMinimal) {
        encoder.encodeSerializableValue(UserMinimal.serializer(), value)
    }
}

@Serializable
data class Pagination(
    val page: Int,
    val limit: Int,
    val total: Int,
    val totalPages: Int
)
