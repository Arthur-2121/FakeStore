package com.fakestore.ui

import com.fakestore.core.LoadState
import com.fakestore.core.LoadingScreen
import com.fakestore.core.ErrorScreen
import com.fakestore.profile.ui.ProfileViewModel
import com.fakestore.profile.ui.ProfileScreen
import com.fakestore.profile.ui.EditProfileScreen
import com.fakestore.profile.ui.ResumeScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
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
fun StoreScreen(model: ProductViewModel, profileModel: ProfileViewModel) {
    var pdfUri by rememberSaveable { mutableStateOf("") }
    val navController = rememberNavController()
    val catalog by model.catalog.collectAsStateWithLifecycle()
    val details by model.details.collectAsStateWithLifecycle()
    val filters by model.filters.collectAsStateWithLifecycle()
    val favorites by model.favorites.collectAsStateWithLifecycle()
    val favoriteError by model.favoriteError.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(favoriteError) {
        favoriteError?.let {
            snackbar.showSnackbar(it)
            model.clearFavoriteError()
        }
    }
    val backStack by navController.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "catalog"
    val tabs = listOf(
        Tab("catalog", "Каталог", Icons.Default.Home),
        Tab("favorites", "Избранное", Icons.Default.Favorite),
        Tab("profile", "Профиль", Icons.Default.Person)
    )
    val isDetails = route == "product/{id}" || route == "favorite/{id}"
    val isFilters = route == "filters"
    val isProfileEdit = route == "editProfile"
    val isResume = route == "resume"

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(when {
                    isDetails -> "Товар"
                    isFilters -> "Фильтры"
                    isProfileEdit -> "Редактирование"
                    isResume -> "Резюме"
                    else -> tabs.firstOrNull { it.route == route }?.title ?: "Каталог"
                }) },
                navigationIcon = {
                    if (isDetails || isFilters || isProfileEdit || isResume) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                        }
                    }
                },
                actions = {
                    if (route == "catalog") {
                        IconButton(onClick = { navController.navigate("filters") }) {
                            BadgedBox(badge = { if (filters.isActive) Badge() }) {
                                Icon(Icons.Default.Settings, contentDescription = "Фильтры")
                            }
                        }
                    }
                }
            )
        },
        bottomBar = {
            if (!isDetails && !isFilters && !isProfileEdit && !isResume) {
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
                        if (state.data.id == id) {
                            val saved = favorites.any { it.id == id }
                            ProductScreen(state.data, saved) {
                                model.toggleFavorite(state.data, saved)
                            }
                        } else LoadingScreen()
                    }
                }
            }
            composable("favorites") {
                FavoritesScreen(favorites) { id -> navController.navigate("favorite/$id") }
            }
            composable("favorite/{id}", arguments = listOf(navArgument("id") { type = NavType.IntType })) { entry ->
                val id = entry.arguments?.getInt("id")
                val product = favorites.firstOrNull { it.id == id }
                if (product != null) {
                    ProductScreen(product, true) { model.toggleFavorite(product, true) }
                } else {
                    EmptyScreen("Товар не найден в избранном")
                }
            }
            composable("filters") {
                FiltersScreen(filters) {
                    model.saveFilters(it)
                    navController.popBackStack()
                }
            }
            composable("profile") {
                ProfileScreen(
                    model = profileModel,
                    onEdit = {
                        profileModel.edit()
                        navController.navigate("editProfile")
                    },
                    onPreview = { uri ->
                        pdfUri = uri
                        navController.navigate("resume")
                    }
                )
            }
            composable("editProfile") {
                EditProfileScreen(profileModel) { navController.popBackStack() }
            }
            composable("resume") {
                ResumeScreen(pdfUri)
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
