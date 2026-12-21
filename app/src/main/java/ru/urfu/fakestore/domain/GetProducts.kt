package ru.urfu.fakestore.domain

class GetProducts(private val repository: ProductRepository) {
    suspend operator fun invoke(category: String? = null) =
        repository.getProducts(category)
}
