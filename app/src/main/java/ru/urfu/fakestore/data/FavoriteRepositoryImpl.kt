package ru.urfu.fakestore.data

import kotlinx.coroutines.flow.map
import ru.urfu.fakestore.domain.FavoriteRepository
import ru.urfu.fakestore.domain.model.Product

class FavoriteRepositoryImpl(private val dao: FavoriteDao) : FavoriteRepository {
    override fun getAll() = dao.getAll().map { rows -> rows.map { it.toProduct() } }

    override suspend fun add(product: Product) {
        dao.insert(product.toFavorite())
    }

    override suspend fun remove(id: Int) {
        dao.delete(id)
    }
}
