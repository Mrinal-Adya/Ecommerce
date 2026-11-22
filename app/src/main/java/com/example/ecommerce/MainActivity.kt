package com.example.ecommerce

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.ecommerce.screens.Screen
import com.example.ecommerce.search.SearchProductsTopBar
import com.example.ecommerce.search.SearchProductsViewModel
import com.example.ecommerce.search.SearchResultsOverlay
import com.example.ecommerce.ui.theme.EcommerceTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EcommerceTheme {
                EcommerceApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EcommerceApp() {
    val navController = rememberNavController()
    val searchViewModel: SearchProductsViewModel = hiltViewModel()
    var isSearchActive by remember { mutableStateOf(false) }
    var activeSearchQuery by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            SearchProductsTopBar(
                isSearchActive = isSearchActive,
                onSearchActiveChange = { active ->
                    isSearchActive = active
                    if (!active) {
                        activeSearchQuery = null
                        searchViewModel.clearSearch()
                    }
                },
                onSearchSubmitted = { query ->
                    activeSearchQuery = query
                    searchViewModel.searchProducts(query)
                },
                onSearchCleared = {
                    isSearchActive = false
                    activeSearchQuery = null
                    searchViewModel.clearSearch()
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Main Navigation Host (Home Page, Category Page, Product Page)
            AppNavHost(
                navController = navController,
                modifier = Modifier.fillMaxSize()
            )

            // Search Results Overlay displayed ONLY when a search is active
            activeSearchQuery?.let { query ->
                SearchResultsOverlay(
                    searchQuery = query,
                    onNavigateToProduct = { productId ->
                        isSearchActive = false
                        activeSearchQuery = null
                        searchViewModel.clearSearch()
                        navController.navigate("${Screen.PRODUCT.route}/$productId")
                    },
                    viewModel = searchViewModel
                )
            }
        }
    }
}
