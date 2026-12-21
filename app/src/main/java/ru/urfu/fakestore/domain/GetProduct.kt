package ru.urfu.fakestore.domain

class GetProduct(private val repository: ProductRepository) {
    suspend operator fun invoke(id: Int) = repository.getProduct(id)
}
