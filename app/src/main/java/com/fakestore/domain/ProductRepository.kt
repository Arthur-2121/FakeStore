package com.fakestore.domain

import com.fakestore.domain.model.Product

interface ProductRepository {
    suspend fun getProducts(category: String?): List<Product>
    suspend fun getProduct(id: Int): Product
}
