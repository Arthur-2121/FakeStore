package ru.urfu.fakestore.data

import ru.urfu.fakestore.domain.model.Product
import ru.urfu.fakestore.domain.model.Rating

data class ProductDto(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rating: RatingDto?
)

data class RatingDto(val rate: Double, val count: Int)

fun ProductDto.toProduct() = Product(
    id, title, price, description, category, image,
    Rating(rating?.rate ?: 0.0, rating?.count ?: 0)
)
