package com.example.ecommerce

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.ecommerce.category.CategoryPage
import com.example.ecommerce.home.HomePage
import com.example.ecommerce.productdetail.ProductPage
import com.example.ecommerce.screens.Screen

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.HOME.route,
        modifier = modifier
    ) {
        composable(Screen.HOME.route) {
            HomePage(
                onNavigateToCategory = {
                    navController.navigate(Screen.CATEGORY.route)
                },
                onNavigateToProduct = { productId ->
                    navController.navigate("${Screen.PRODUCT.route}/$productId")
                }
            )
        }
        composable(Screen.CATEGORY.route) {
            CategoryPage(
                onNavigateToProduct = { productId ->
                    navController.navigate("${Screen.PRODUCT.route}/$productId")
                }
            )
        }
        composable(
            route = "${Screen.PRODUCT.route}/{productId}",
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.IntType
                    defaultValue = 1
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getInt("productId") ?: 1
            ProductPage(productId = productId)
        }
    }
}
