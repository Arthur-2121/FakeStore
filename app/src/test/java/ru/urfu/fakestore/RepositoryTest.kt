package ru.urfu.fakestore

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import ru.urfu.fakestore.data.ProductRepositoryImpl
import ru.urfu.fakestore.data.RetrofitClient
import ru.urfu.fakestore.domain.GetProduct
import ru.urfu.fakestore.domain.GetProducts

class RepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var repository: ProductRepositoryImpl

    private val product = """
        {"id":9,"title":"Наушники","price":49.99,"description":"Описание",
        "category":"electronics","image":"https://example.com/image.png",
        "rating":{"rate":4.5,"count":20}}
    """.trimIndent()

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
        repository = ProductRepositoryImpl(RetrofitClient.create(server.url("/").toString()))
    }

    @After
    fun stop() {
        server.shutdown()
    }

    @Test
    fun loadProducts() = runBlocking {
        server.enqueue(MockResponse().setBody("[$product]"))
        val products = GetProducts(repository)()
        assertEquals(9, products.single().id)
        assertEquals(49.99, products.single().price, 0.001)
        assertEquals(4.5, products.single().rating.rate, 0.001)
        assertEquals("/products?sort=asc", server.takeRequest().path)
    }

    @Test
    fun filterCategory() = runBlocking {
        server.enqueue(MockResponse().setBody("[$product]"))
        val products = GetProducts(repository)("electronics")
        assertEquals("electronics", products.single().category)
        assertEquals("/products/category/electronics", server.takeRequest().path)
    }

    @Test
    fun loadDetails() = runBlocking {
        server.enqueue(MockResponse().setBody(product))
        val result = GetProduct(repository)(9)
        assertEquals("Наушники", result.title)
        assertEquals("/products/9", server.takeRequest().path)
    }

    @Test
    fun serverError() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))
        try {
            GetProducts(repository)()
            fail("Ожидалась ошибка HTTP")
        } catch (e: HttpException) {
            assertEquals(500, e.code())
        }
    }
}
