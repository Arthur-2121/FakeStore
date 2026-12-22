package com.fakestore.ui

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.fakestore.domain.model.Filters

class FilterCache(initial: Filters) {
    private val _filters = MutableStateFlow(initial)
    val filters = _filters.asStateFlow()

    fun update(filters: Filters) {
        _filters.value = filters
    }
}
