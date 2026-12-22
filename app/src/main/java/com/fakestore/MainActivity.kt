package com.fakestore

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.fakestore.ui.StoreScreen
import com.fakestore.ui.ProductViewModel
import com.fakestore.data.ProductRepositoryImpl
import com.fakestore.data.RetrofitClient
import com.fakestore.domain.GetProducts
import com.fakestore.domain.GetProduct

class MainActivity : ComponentActivity() {
    private val model by viewModels<ProductViewModel> {
        viewModelFactory {
            initializer {
                val repository = ProductRepositoryImpl(RetrofitClient.api)
                ProductViewModel(GetProducts(repository), GetProduct(repository))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = lightColorScheme(
                    primary = Color(0xFF315D85),
                    secondary = Color(0xFF526D82),
                    background = Color(0xFFF5F7F9),
                    surface = Color.White
                )
            ) {
                StoreScreen(model)
            }
        }
    }
}
