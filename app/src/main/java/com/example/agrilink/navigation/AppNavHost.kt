package com.example.agrilink.navigation

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.agrilink.data.ProductViewModel
import com.example.agrilink.ui.screens.product.PostProductScreen
import com.example.agrilink.ui.screens.product.ProductListScreen
import com.example.agrilink.ui.theme.screens.SplashScreen
import com.example.agrilink.ui.theme.screens.ai.AIAssistantScreen
import com.example.agrilink.ui.theme.screens.auth.LoginScreen
import com.example.agrilink.ui.theme.screens.dashboard.BuyerDashboardScreen
import com.example.agrilink.ui.theme.screens.farmers.FarmersListScreen
import com.example.agrilink.ui.theme.screens.home.FarmerDashboardScreen
import com.example.agrilink.ui.theme.screens.orders.MyOrdersScreen
import com.example.agrilink.ui.theme.screens.orders.PlaceOrderScreen
import com.example.agrilink.ui.theme.screens.orders.ViewOrderScreen
import com.example.agrilink.ui.theme.screens.profile.ProfileScreen
import com.example.agrilink.ui.theme.screens.signup.SignUpScreen

@Composable
fun AppNavHost(
    navController: NavHostController,
    productViewModel: ProductViewModel = ProductViewModel()
) {
    val context: Context = LocalContext.current

    NavHost(navController = navController, startDestination = ROUTE_SPLASH) {


        composable(ROUTE_LOGIN) { LoginScreen(navController) }
        composable(ROUTE_SIGNUP) { SignUpScreen(navController) }
        composable(ROUTE_BUYER_DASHBOARD) { BuyerDashboardScreen(navController) }
        composable(ROUTE_FARMER_DASHBOARD) { FarmerDashboardScreen(navController) }
        composable(ROUTE_FARMERS_LIST) { FarmersListScreen(navController) }
        composable(ROUTE_PRODUCT_LIST) { ProductListScreen(productViewModel) }
        composable(ROUTE_POST_PRODUCT) { PostProductScreen(navController, productViewModel) }
        composable(ROUTE_MY_ORDERS) { MyOrdersScreen(navController) }
        composable(ROUTE_PLACE_ORDER) { PlaceOrderScreen(navController) }
        composable(ROUTE_PROFILE) { ProfileScreen(navController) }
        composable(ROUTE_AI_ASSISTANT) { AIAssistantScreen(navController) }
        composable(ROUTE_VIEW_ORDER) { ViewOrderScreen(navController) }
        composable(ROUTE_SPLASH) { SplashScreen(navController) }
    }
}
