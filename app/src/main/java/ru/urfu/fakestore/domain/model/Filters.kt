package ru.urfu.fakestore.domain.model

data class Filters(
    val category: String? = null,
    val query: String = "",
    val minRating: Int = 0
) {
    val isActive: Boolean
        get() = category != null || query.isNotBlank() || minRating > 0

    fun applyTo(products: List<Product>): List<Product> = products.filter {
        (category == null || it.category == category) &&
            it.title.contains(query.trim(), ignoreCase = true) &&
            it.rating.rate >= minRating
    }
}
