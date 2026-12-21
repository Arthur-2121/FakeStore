package ru.urfu.fakestore.domain.model

import java.util.Locale

data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val image: String,
    val rating: Rating
)

data class Rating(val rate: Double, val count: Int)

fun Product.priceText(): String = String.format(Locale.US, "$%.2f", price)

fun Product.categoryName(): String = when (category) {
    "men's clothing" -> "Мужская одежда"
    "women's clothing" -> "Женская одежда"
    "electronics" -> "Электроника"
    "jewelery" -> "Украшения"
    else -> category
}
