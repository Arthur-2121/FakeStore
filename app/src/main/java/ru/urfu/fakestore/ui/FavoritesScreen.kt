package ru.urfu.fakestore.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.urfu.fakestore.domain.model.Product

@Composable
fun FavoritesScreen(products: List<Product>, onProductClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (products.isEmpty()) {
            item { Text("В избранном пока ничего нет") }
        }
        items(products, key = { it.id }) { product ->
            ProductItem(product) { onProductClick(product.id) }
        }
    }
}
