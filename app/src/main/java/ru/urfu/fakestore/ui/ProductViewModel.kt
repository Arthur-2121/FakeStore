package ru.urfu.fakestore.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import ru.urfu.fakestore.data.MockProducts

class ProductViewModel : ViewModel() {
    private val _products = MutableStateFlow(MockProducts.products)
    val products = _products.asStateFlow()
}
