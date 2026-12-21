package ru.urfu.fakestore.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private data class Tab(val route: String, val title: String, val icon: ImageVector)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreScreen(model: ProductViewModel) {
    val navController = rememberNavController()
    val catalog by model.catalog.collectAsStateWithLifecycle()
    val details by model.details.collectAsStateWithLifecycle()
    val category by model.category.collectAsStateWithLifecycle()
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "catalog"
    val tabs = listOf(
        Tab("catalog", "Каталог", Icons.Default.Home),
        Tab("favorites", "Избранное", Icons.Default.Favorite),
        Tab("profile", "Профиль", Icons.Default.Person)
    )
    val isDetails = route == "product/{id}"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isDetails) "Товар" else tabs.firstOrNull { it.route == route }?.title ?: "Каталог") },
                navigationIcon = {
                    if (isDetails) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!isDetails) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "catalog",
            modifier = Modifier.padding(padding)
        ) {
            composable("catalog") {
                CatalogScreen(
                    state = catalog,
                    selectedCategory = category,
                    onCategoryClick = model::selectCategory,
                    onRefresh = model::loadProducts,
                    onProductClick = { id -> navController.navigate("product/$id") }
                )
            }
            composable("product/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id") ?: return@composable
                LaunchedEffect(id) {
                    model.loadDetails(id)
                }
                when (val state = details) {
                    LoadState.Loading -> LoadingScreen()
                    is LoadState.Error -> ErrorScreen(state.message) { model.loadDetails(id) }
                    is LoadState.Success -> {
                        if (state.data.id == id) ProductScreen(state.data) else LoadingScreen()
                    }
                }
            }
            composable("favorites") {
                EmptyScreen("В избранном пока ничего нет")
            }
            composable("profile") {
                EmptyScreen("Профиль будет добавлен позже")
            }
        }
    }
}

@Composable
private fun EmptyScreen(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message)
    }
}
