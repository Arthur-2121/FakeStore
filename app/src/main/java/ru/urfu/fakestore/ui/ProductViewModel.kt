package ru.urfu.fakestore.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import ru.urfu.fakestore.domain.GetProduct
import ru.urfu.fakestore.domain.GetProducts
import ru.urfu.fakestore.domain.model.Product
import java.io.IOException

class ProductViewModel(
    private val getProducts: GetProducts,
    private val getProduct: GetProduct
) : ViewModel() {
    private val _catalog = MutableStateFlow<LoadState<List<Product>>>(LoadState.Loading)
    val catalog = _catalog.asStateFlow()

    private val _details = MutableStateFlow<LoadState<Product>>(LoadState.Loading)
    val details = _details.asStateFlow()

    private val _category = MutableStateFlow<String?>(null)
    val category = _category.asStateFlow()

    private var catalogJob: Job? = null
    private var detailsJob: Job? = null

    init {
        loadProducts()
    }

    fun selectCategory(category: String?) {
        if (_category.value != category) {
            _category.value = category
            loadProducts()
        }
    }

    fun loadProducts() {
        catalogJob?.cancel()
        _catalog.value = LoadState.Loading
        val selected = _category.value
        catalogJob = viewModelScope.launch {
            try {
                _catalog.value = LoadState.Success(getProducts(selected))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _catalog.value = LoadState.Error(errorMessage(e))
            }
        }
    }

    fun loadDetails(id: Int) {
        detailsJob?.cancel()
        _details.value = LoadState.Loading
        detailsJob = viewModelScope.launch {
            try {
                _details.value = LoadState.Success(getProduct(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _details.value = LoadState.Error(errorMessage(e))
            }
        }
    }

    private fun errorMessage(e: Exception): String = when (e) {
        is IOException -> "Не удалось подключиться. Проверьте интернет."
        is HttpException -> "Ошибка сервера (${e.code()})"
        else -> "Не удалось загрузить данные"
    }
}
