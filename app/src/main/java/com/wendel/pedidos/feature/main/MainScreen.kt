package com.wendel.pedidos.feature.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.wendel.pedidos.core.navigation.ExploreTab
import com.wendel.pedidos.core.navigation.HomeTab
import com.wendel.pedidos.core.navigation.OrdersTab
import com.wendel.pedidos.core.navigation.ProfileTab
import com.wendel.pedidos.feature.explore.ExploreScreen
import com.wendel.pedidos.feature.home.HomeScreen
import com.wendel.pedidos.feature.orders.OrdersScreen
import com.wendel.pedidos.feature.profile.ProfileScreen

private data class Tab(
    val route: Any,
    val label: String,
    val icon: ImageVector,
)

@Composable
fun MainScreen(
    onOpenRestaurant: (String) -> Unit,
    onOpenCart: () -> Unit,
    onOpenOrder: (String) -> Unit,
    modifier: Modifier = Modifier,
    cartViewModel: com.wendel.pedidos.feature.cart.CartViewModel = hiltViewModel(),
) {
    val tabNavController = rememberNavController()
    val cart by cartViewModel.cart.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        bottomBar = { MainBottomBar(tabNavController = tabNavController) },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            NavHost(
                navController = tabNavController,
                startDestination = HomeTab,
            ) {
                composable<HomeTab> {
                    HomeScreen(
                        onOpenRestaurant = onOpenRestaurant,
                        onOpenExplore = { tabNavController.navigateTab(ExploreTab) },
                    )
                }
                composable<ExploreTab> {
                    ExploreScreen(onOpenRestaurant = onOpenRestaurant)
                }
                composable<OrdersTab> {
                    OrdersScreen(
                        onOpenOrder = onOpenOrder,
                        onGoHome = { tabNavController.navigateTab(HomeTab) },
                    )
                }
                composable<ProfileTab> {
                    ProfileScreen()
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = !cart.isEmpty,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp),
                enter = androidx.compose.animation.slideInVertically { it } +
                    androidx.compose.animation.fadeIn(),
                exit = androidx.compose.animation.slideOutVertically { it } +
                    androidx.compose.animation.fadeOut(),
            ) {
                CartFloatingBar(
                    itemCount = cart.itemCount,
                    total = cart.total,
                    onClick = onOpenCart,
                )
            }
        }
    }
}

@Composable
private fun CartFloatingBar(itemCount: Int, total: Double, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                androidx.compose.material.icons.Icons.Filled.ShoppingCart,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Ver carrito · $itemCount ${if (itemCount == 1) "item" else "items"}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = com.wendel.pedidos.core.common.format.Format.price(total),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun MainBottomBar(tabNavController: NavHostController) {
    val tabs = listOf(
        Tab(HomeTab, "Inicio", Icons.Filled.Home),
        Tab(ExploreTab, "Buscar", Icons.Filled.Search),
        Tab(OrdersTab, "Pedidos", Icons.Filled.ReceiptLong),
        Tab(ProfileTab, "Perfil", Icons.Filled.Person),
    )
    val backStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp) {
        tabs.forEach { tab ->
            val selected = currentRoute == routeName(tab.route)
            NavigationBarItem(
                selected = selected,
                onClick = { tabNavController.navigateTab(tab.route) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
}

private fun routeName(route: Any): String =
    when (route) {
        HomeTab -> HomeTab.serializer().descriptor.serialName
        ExploreTab -> ExploreTab.serializer().descriptor.serialName
        OrdersTab -> OrdersTab.serializer().descriptor.serialName
        ProfileTab -> ProfileTab.serializer().descriptor.serialName
        else -> ""
    }

private fun NavHostController.navigateTab(route: Any) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
