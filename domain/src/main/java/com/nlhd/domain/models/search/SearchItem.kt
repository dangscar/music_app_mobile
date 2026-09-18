package com.nlhd.domain.models.search

import kotlinx.serialization.Serializable

@Serializable
sealed class SearchItem {
    abstract val _id: String
    abstract val type: String
    abstract val name: String
    abstract val image: String
    abstract val subtitle: String
}