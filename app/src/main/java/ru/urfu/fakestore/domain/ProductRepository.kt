package ru.urfu.fakestore.domain

import ru.urfu.fakestore.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(category: String?): List<Product>
    suspend fun getProduct(id: Int): Product
}
