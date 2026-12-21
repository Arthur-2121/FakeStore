package ru.urfu.fakestore.domain

import kotlinx.coroutines.flow.Flow
import ru.urfu.fakestore.domain.model.Product

interface FavoriteRepository {
    fun getAll(): Flow<List<Product>>
    suspend fun add(product: Product)
    suspend fun remove(id: Int)
}
