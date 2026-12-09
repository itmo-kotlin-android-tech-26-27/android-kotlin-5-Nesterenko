package ru.performanceugc.lr3.data

import javax.inject.Inject
import ru.performanceugc.lr3.data.network.ProductSearchApi
import ru.performanceugc.lr3.domain.isWebLink
import ru.performanceugc.lr3.domain.model.ReferenceProduct

class ProductReferenceRepository @Inject constructor(
    private val api: ProductSearchApi,
) {
    suspend fun search(query: String): List<ReferenceProduct> =
        api.search(query).products.map { product ->
            ReferenceProduct(
                id = product.id,
                title = product.title,
                brand = product.brand?.takeIf { it.isNotBlank() },
                description = product.description,
                imageUrl = product.thumbnail?.takeIf {
                    it.startsWith("https://", ignoreCase = true) && isWebLink(it)
                },
            )
        }
}
