package ru.performanceugc.lr3.data.network

import kotlinx.serialization.Serializable

@Serializable
data class ProductSearchResponseDto(val products: List<ProductDto>)
