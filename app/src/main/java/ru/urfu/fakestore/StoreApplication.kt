package ru.urfu.fakestore

import android.app.Application
import android.content.Context
import androidx.room.Room
import ru.urfu.fakestore.data.FavoriteDatabase
import ru.urfu.fakestore.data.FavoriteRepositoryImpl
import ru.urfu.fakestore.data.FilterPreferences
import ru.urfu.fakestore.data.ProductRepositoryImpl
import ru.urfu.fakestore.data.ProfileRepositoryImpl
import ru.urfu.fakestore.ui.ProfileViewModel
import ru.urfu.fakestore.data.RetrofitClient
import ru.urfu.fakestore.domain.GetProduct
import ru.urfu.fakestore.domain.GetProducts
import ru.urfu.fakestore.ui.FilterCache
import ru.urfu.fakestore.ui.ProductViewModel

class StoreApplication : Application() {
    val container by lazy { StoreContainer(this) }
}

class StoreContainer(context: Context) {
    private val profile = ProfileRepositoryImpl(context)
    private val preferences = FilterPreferences(context)
    private val filterCache = FilterCache(preferences.load())
    private val database = Room.databaseBuilder(
        context, FavoriteDatabase::class.java, "favorites.db"
    ).build()
    private val favorites = FavoriteRepositoryImpl(database.favoriteDao())
    private val products = ProductRepositoryImpl(RetrofitClient.api)

    fun createProfileViewModel() = ProfileViewModel(profile)

    fun createViewModel() = ProductViewModel(
        GetProducts(products), GetProduct(products), preferences, filterCache, favorites
    )
}
