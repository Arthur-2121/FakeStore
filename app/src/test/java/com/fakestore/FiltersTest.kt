package com.fakestore

import org.junit.Assert.*
import org.junit.Test
import com.fakestore.data.toFavorite
import com.fakestore.data.toProduct
import com.fakestore.domain.model.Filters
import com.fakestore.domain.model.Product
import com.fakestore.domain.model.Rating
import com.fakestore.ui.FilterCache

class FiltersTest {
    private val first = Product(1, "Headphones", 30.0, "Описание", "electronics", "", Rating(4.5, 12))
    private val second = Product(2, "Phone case", 10.0, "Описание", "electronics", "", Rating(3.0, 5))
    private val third = Product(3, "Ring", 20.0, "Описание", "jewelery", "", Rating(5.0, 8))
    private val products = listOf(first, second, third)

    @Test
    fun defaultFilters() {
        assertFalse(Filters().isActive)
        assertEquals(products, Filters().applyTo(products))
    }

    @Test
    fun combinedFilters() {
        val filters = Filters("electronics", "PHONE", 4)
        assertTrue(filters.isActive)
        assertEquals(listOf(first), filters.applyTo(products))
    }

    @Test
    fun badgeAfterReset() {
        val cache = FilterCache(Filters(query = "ring"))
        assertTrue(cache.filters.value.isActive)
        cache.update(Filters())
        assertFalse(cache.filters.value.isActive)
    }

    @Test
    fun favoriteMapping() {
        assertEquals(first, first.toFavorite().toProduct())
    }
}
