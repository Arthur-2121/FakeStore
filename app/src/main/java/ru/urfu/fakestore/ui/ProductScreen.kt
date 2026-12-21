package ru.urfu.fakestore.ui

import coil.compose.AsyncImage
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import ru.urfu.fakestore.R
import ru.urfu.fakestore.domain.model.Product
import ru.urfu.fakestore.domain.model.categoryName
import ru.urfu.fakestore.domain.model.priceText

@Composable
fun ProductScreen(product: Product, isFavorite: Boolean, onFavoriteClick: () -> Unit) {

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        ConstraintLayout(Modifier.fillMaxWidth()) {
            val (picture, title, price, category, rating) = createRefs()

            ProductPicture(product, Modifier.size(120.dp, 150.dp).constrainAs(picture) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
            })
            Text(product.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                modifier = Modifier.constrainAs(title) {
                    start.linkTo(picture.end, margin = 16.dp)
                    end.linkTo(parent.end)
                    top.linkTo(parent.top)
                    width = Dimension.fillToConstraints
                })
            Text(product.priceText(), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.constrainAs(price) {
                    start.linkTo(title.start)
                    top.linkTo(title.bottom, margin = 10.dp)
                })
            Text(product.categoryName(), style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.constrainAs(category) {
                    start.linkTo(title.start)
                    end.linkTo(parent.end)
                    top.linkTo(price.bottom, margin = 8.dp)
                    width = Dimension.fillToConstraints
                })
            Text("Рейтинг: ${product.rating.rate} (отзывов: ${product.rating.count})",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.constrainAs(rating) {
                    start.linkTo(title.start)
                    end.linkTo(parent.end)
                    top.linkTo(category.bottom, margin = 6.dp)
                    width = Dimension.fillToConstraints
                })
        }
        Button(onClick = onFavoriteClick, modifier = Modifier.fillMaxWidth()) {
            Text(if (isFavorite) "Удалить из избранного" else "В избранное")
        }
        Text("Описание", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(product.description, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun ProductPicture(product: Product, modifier: Modifier = Modifier) {
    val picture = when {
        product.id == 1 -> R.drawable.ic_bag
        product.category == "electronics" -> R.drawable.ic_electronics
        product.category == "jewelery" -> R.drawable.ic_jewelry
        else -> R.drawable.ic_clothes
    }
    Box(
        modifier = modifier.background(Color(0xFFE7EDF3), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = product.image,
            placeholder = painterResource(picture),
            error = painterResource(picture),
            fallback = painterResource(picture),
            contentDescription = product.title,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize().padding(10.dp)
        )
    }
}
