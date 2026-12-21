package ru.urfu.fakestore.data

import android.content.Context
import ru.urfu.fakestore.domain.model.Filters

class FilterPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("filters", Context.MODE_PRIVATE)

    fun load() = Filters(
        category = preferences.getString("category", null),
        query = preferences.getString("query", "") ?: "",
        minRating = preferences.getInt("minRating", 0)
    )

    fun save(filters: Filters) {
        preferences.edit()
            .putString("category", filters.category)
            .putString("query", filters.query)
            .putInt("minRating", filters.minRating)
            .apply()
    }
}
