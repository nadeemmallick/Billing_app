package com.billing.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.billing.app.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val SECTION = "section/{division}"
    const val CUSTOMERS = "customers/{division}"
    const val CUSTOMER_DETAIL = "customer/{id}"
    const val CUSTOMER_EDIT = "customer-edit/{division}?id={id}"
    const val PRODUCTS = "products/{division}"
    const val PRODUCT_EDIT = "product-edit/{division}?id={id}"
    const val BILLS = "bills/{division}"
    const val BILL_NEW = "bill-new/{division}"
    const val BILL_DETAIL = "bill/{id}"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen()
        }
    }
}

