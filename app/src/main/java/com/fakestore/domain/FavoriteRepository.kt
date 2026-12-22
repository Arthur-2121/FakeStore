package com.fakestore.domain

import kotlinx.coroutines.flow.Flow
import com.fakestore.domain.model.Product

interface FavoriteRepository {
    fun getAll(): Flow<List<Product>>
    suspend fun add(product: Product)
    suspend fun remove(id: Int)
}
