package com.wendel.pedidos.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wendel.pedidos.core.designsystem.component.CategoryItem
import com.wendel.pedidos.core.designsystem.component.EmptyState
import com.wendel.pedidos.core.designsystem.component.PromoBannerCard
import com.wendel.pedidos.core.designsystem.component.RestaurantCard
import com.wendel.pedidos.core.designsystem.component.SearchPill
import com.wendel.pedidos.core.designsystem.component.ShimmerRestaurantItem

@Composable
fun HomeScreen(
    onOpenRestaurant: (String) -> Unit,
    onOpenExplore: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 16.dp),
    ) {
        item { HomeHeader(userName = state.userName) }
        item {
            SearchPill(
                placeholder = "¿Qué quieres comer hoy?",
                onClick = onOpenExplore,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(state.categories.size) { index ->
                    CategoryItem(category = state.categories[index], onClick = onOpenExplore)
                }
            }
        }
        if (state.isLoading) {
            items(6) {
                ShimmerRestaurantItem()
            }
        } else if (state.errorMessage != null) {
            item {
                EmptyState(
                    emoji = "📡",
                    title = "No pudimos cargar el catálogo",
                    subtitle = state.errorMessage.orEmpty(),
                    actionLabel = "Reintentar",
                    onAction = viewModel::refresh,
                )
            }
        } else {
            item {
                PromoRow()
            }
            item {
                Text(
                    text = "Restaurantes cerca de ti",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            val list = state.filteredRestaurants
            if (list.isEmpty()) {
                item {
                    EmptyState(
                        emoji = "🔍",
                        title = "Sin resultados",
                        subtitle = "No encontramos restaurantes para \"${state.searchQuery}\".",
                    )
                }
            } else {
                items(list.size) { index ->
                    Box(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
                        RestaurantCard(
                            restaurant = list[index],
                            onClick = { onOpenRestaurant(list[index].id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(userName: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (userName.isBlank()) "¡Hola! 👋" else "¡Hola, ${userName.split(" ").first()}! 👋",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Place,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Entregar en ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Jr. Cusco 305, Bellavista",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Icon(
                        imageVector = Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Filled.NotificationsNone,
                    contentDescription = "Notificaciones",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
private fun PromoRow() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(3) { index ->
            when (index) {
                0 -> PromoBannerCard(
                    title = "Envío gratis",
                    subtitle = "En pedidos desde S/ 30",
                    emoji = "🚀",
                )

                1 -> PromoBannerCard(
                    title = "2x1 en polladas",
                    subtitle = "Solo hoy en tus pollerías favoritas",
                    emoji = "🍗",
                )

                else -> PromoBannerCard(
                    title = "Menú del día",
                    subtitle = "Desde S/ 10 con entrada y refresco",
                    emoji = "🍱",
                )
            }
        }
    }
}
