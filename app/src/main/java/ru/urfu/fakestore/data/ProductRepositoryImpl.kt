package ru.urfu.fakestore.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import ru.urfu.fakestore.domain.ProductRepository
import ru.urfu.fakestore.domain.model.Product

class ProductRepositoryImpl(private val api: StoreApi) : ProductRepository {
    override suspend fun getProducts(category: String?): List<Product> = withContext(Dispatchers.IO) {
        val products = if (category == null) api.getProducts() else api.getProductsByCategory(category)
        products.map { it.toProduct() }
    }

    override suspend fun getProduct(id: Int): Product = withContext(Dispatchers.IO) {
        api.getProduct(id).toProduct()
    }
}
