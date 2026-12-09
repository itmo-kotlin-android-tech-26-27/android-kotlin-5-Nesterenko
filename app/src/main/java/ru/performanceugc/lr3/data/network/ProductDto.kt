package ru.performanceugc.lr3.data.network

import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    val id: Int,
    val title: String,
    val brand: String? = null,
    val description: String = "",
    val thumbnail: String? = null,
)
