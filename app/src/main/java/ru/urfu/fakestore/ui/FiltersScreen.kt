package ru.urfu.fakestore.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.urfu.fakestore.domain.model.Filters
import kotlin.math.roundToInt

val categories = listOf(
    null to "Все",
    "electronics" to "Электроника",
    "jewelery" to "Украшения",
    "men's clothing" to "Мужская одежда",
    "women's clothing" to "Женская одежда"
)

@Composable
fun FiltersScreen(filters: Filters, onDone: (Filters) -> Unit) {
    var category by rememberSaveable { mutableStateOf(filters.category) }
    var query by rememberSaveable { mutableStateOf(filters.query) }
    var rating by rememberSaveable { mutableStateOf(filters.minRating) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Название товара") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Text("Категория")
        categories.forEach { (value, label) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = category == value, onClick = { category = value })
                Text(label)
            }
        }
        Text("Минимальный рейтинг: $rating")
        Slider(
            value = rating.toFloat(),
            onValueChange = { rating = it.roundToInt() },
            valueRange = 0f..5f,
            steps = 4
        )
        Button(
            onClick = { onDone(Filters(category, query.trim(), rating)) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Готово") }
        TextButton(onClick = {
            category = null
            query = ""
            rating = 0
        }) { Text("Сбросить") }
    }
}
