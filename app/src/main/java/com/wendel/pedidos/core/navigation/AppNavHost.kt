package com.wendel.pedidos.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.designsystem.component.FullScreenLoader
import com.wendel.pedidos.feature.auth.LoginScreen
import com.wendel.pedidos.feature.auth.RegisterScreen
import com.wendel.pedidos.feature.cart.CartScreen
import com.wendel.pedidos.feature.checkout.CheckoutScreen
import com.wendel.pedidos.feature.main.MainScreen
import com.wendel.pedidos.feature.orders.OrderDetailScreen
import com.wendel.pedidos.feature.orders.OrdersScreen
import com.wendel.pedidos.feature.restaurants.RestaurantDetailScreen

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    viewModel: AppNavHostViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()

    // Autoridad única de redirecciones de sesión (logout y expiración de tokens).
    LaunchedEffect(Unit) {
        val loginRouteName = LoginRoute.serializer().descriptor.serialName
        viewModel.sessionEvents.collect { event ->
            when (event) {
                is SessionEvent.LoggedOut, is SessionEvent.SessionExpired -> {
                    val current = navController.currentDestination
                    if (current == null || current.route != loginRouteName) {
                        navController.navigate(LoginRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = true
                            }
                        }
                    }
                }
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (val start = startDestination) {
            null -> FullScreenLoader(modifier = Modifier.align(Alignment.Center))

            else -> NavHost(
                navController = navController,
                startDestination = start,
                modifier = Modifier.fillMaxSize(),
            ) {
                composable<LoginRoute> {
                    LoginScreen(
                        onNavigateToRegister = { navController.navigate(RegisterRoute) },
                        onAuthenticated = {
                            navController.navigate(MainRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        },
                    )
                }
                composable<RegisterRoute> {
                    RegisterScreen(
                        onBack = { navController.popBackStack() },
                        onRegistered = {
                            navController.navigate(MainRoute) {
                                popUpTo(RegisterRoute) { inclusive = true }
                            }
                        },
                    )
                }
                composable<MainRoute> {
                    MainScreen(
                        onOpenRestaurant = { restaurantId ->
                            navController.navigate(RestaurantDetailRoute(restaurantId))
                        },
                        onOpenCart = { navController.navigate(CartRoute) },
                        onOpenOrder = { orderId ->
                            navController.navigate(OrderDetailRoute(orderId))
                        },
                    )
                }
                composable<RestaurantDetailRoute> {
                    RestaurantDetailScreen(onBack = { navController.popBackStack() })
                }
                composable<CartRoute> {
                    CartScreen(
                        onBack = { navController.popBackStack() },
                        onContinue = { _ ->
                            navController.navigate(CheckoutRoute)
                        },
                    )
                }
                composable<CheckoutRoute> {
                    CheckoutScreen(
                        onBack = { navController.popBackStack() },
                        onOrderPlaced = { orderId ->
                            navController.navigate(OrderDetailRoute(orderId)) {
                                popUpTo(MainRoute) { inclusive = false }
                            }
                        },
                    )
                }
                composable<OrderDetailRoute> {
                    OrderDetailScreen(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
