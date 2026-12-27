package com.fakestore

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.fakestore.data.FavoriteDatabase
import com.fakestore.data.FavoriteRepositoryImpl
import com.fakestore.data.FilterPreferences
import com.fakestore.data.ProductRepositoryImpl
import com.fakestore.data.ProfileRepositoryImpl
import com.fakestore.ui.ProfileViewModel
import com.fakestore.reminder.ReminderScheduler
import com.fakestore.data.RetrofitClient
import com.fakestore.domain.GetProduct
import com.fakestore.domain.GetProducts
import com.fakestore.ui.FilterCache
import com.fakestore.ui.ProductViewModel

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

    private val reminders = ReminderScheduler(context)

    fun createProfileViewModel() = ProfileViewModel(profile, reminders)

    fun createViewModel() = ProductViewModel(
        GetProducts(products), GetProduct(products), preferences, filterCache, favorites
    )
}
