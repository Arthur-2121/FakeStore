package com.fakestore.data

import kotlinx.coroutines.flow.map
import com.fakestore.domain.FavoriteRepository
import com.fakestore.domain.model.Product

class FavoriteRepositoryImpl(private val dao: FavoriteDao) : FavoriteRepository {
    override fun getAll() = dao.getAll().map { rows -> rows.map { it.toProduct() } }

    override suspend fun add(product: Product) {
        dao.insert(product.toFavorite())
    }

    override suspend fun remove(id: Int) {
        dao.delete(id)
    }
}
