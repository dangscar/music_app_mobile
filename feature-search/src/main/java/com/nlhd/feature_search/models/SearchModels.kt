package com.nlhd.feature_search.models

sealed class SearchResultItem {
    data class Suggestion(val text: String, val isHistory: Boolean = false) : SearchResultItem()
    data class Media(val id: String, val title: String, val subtitle: String, val imageUrl: String, val type: String) : SearchResultItem()
}

data class CategoryItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val color: Int
)

data class DiscoverItem(
    val id: String,
    val imageUrl: String,
    val tag: String
)
