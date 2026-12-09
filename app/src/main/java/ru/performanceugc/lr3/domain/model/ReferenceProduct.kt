package ru.performanceugc.lr3.domain.model

data class ReferenceProduct(
    val id: Int,
    val title: String,
    val brand: String?,
    val description: String,
    val imageUrl: String?,
)
