package com.fakestore

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import com.fakestore.data.MockProducts
import com.fakestore.model.categoryName
import com.fakestore.model.priceText

class MockProductsTest {
    @Test
    fun productIds() {
        val products = MockProducts.products
        assertTrue(products.isNotEmpty())
        assertEquals(products.size, products.map { it.id }.distinct().size)
    }

    @Test
    fun findProduct() {
        assertEquals("Рюкзак для города", MockProducts.getProduct(1)?.title)
        assertNull(MockProducts.getProduct(-1))
    }

    @Test
    fun productText() {
        val product = requireNotNull(MockProducts.getProduct(1))
        assertEquals("$39.90", product.priceText())
        assertEquals("Мужская одежда", product.categoryName())
    }
}
