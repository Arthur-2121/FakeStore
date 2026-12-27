package com.fakestore.ui

import com.fakestore.core.LoadState

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.fakestore.domain.GetProduct
import com.fakestore.domain.FavoriteRepository
import com.fakestore.data.FilterPreferences
import com.fakestore.domain.model.Filters
import com.fakestore.domain.GetProducts
import com.fakestore.domain.model.Product
import java.io.IOException

class ProductViewModel(
    private val getProducts: GetProducts,
    private val getProduct: GetProduct,
    private val preferences: FilterPreferences,
    private val filterCache: FilterCache,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {
    private val _catalog = MutableStateFlow<LoadState<List<Product>>>(LoadState.Loading)
    val catalog = _catalog.asStateFlow()

    private val _details = MutableStateFlow<LoadState<Product>>(LoadState.Loading)
    val details = _details.asStateFlow()

    val filters = filterCache.filters
    val favorites = favoriteRepository.getAll().stateIn(
        viewModelScope, SharingStarted.Eagerly, emptyList()
    )
    private val _favoriteError = MutableStateFlow<String?>(null)
    val favoriteError = _favoriteError.asStateFlow()

    private var catalogJob: Job? = null
    private var detailsJob: Job? = null

    init {
        loadProducts()
    }

    fun saveFilters(filters: Filters) {
        preferences.save(filters)
        filterCache.update(filters)
        loadProducts()
    }

    fun toggleFavorite(product: Product, isFavorite: Boolean) {
        viewModelScope.launch {
            try {
                if (isFavorite) favoriteRepository.remove(product.id)
                else favoriteRepository.add(product)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _favoriteError.value = "Не удалось изменить избранное"
            }
        }
    }

    fun clearFavoriteError() {
        _favoriteError.value = null
    }

    fun loadProducts() {
        catalogJob?.cancel()
        _catalog.value = LoadState.Loading
        val selected = filters.value
        catalogJob = viewModelScope.launch {
            try {
                _catalog.value = LoadState.Success(selected.applyTo(getProducts(selected.category)))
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
