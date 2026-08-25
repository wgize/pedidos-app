package com.wendel.pedidos.feature.orders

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wendel.pedidos.core.common.format.Format
import com.wendel.pedidos.core.designsystem.component.EmptyState
import com.wendel.pedidos.core.designsystem.component.StatusChip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersScreen(
    onOpenOrder: (orderId: String) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            text = "Pedidos",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
        )

        if (state.isLoading) {
            Box(Modifier.fillMaxSize())
        } else if (state.orders.isEmpty()) {
            EmptyState(
                emoji = "🛍️",
                title = "Aún no tienes pedidos",
                subtitle = "Cuando hagas tu primer pedido aparecerá aquí con su seguimiento.",
                actionLabel = "Ver restaurantes",
                onAction = onGoHome,
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.orders.size, key = { state.orders[it].id }) { index ->
                    val order = state.orders[index]
                    OrderCard(
                        code = order.code,
                        restaurantName = order.restaurantName,
                        status = order.status,
                        total = order.total,
                        itemCount = order.items.sumOf { it.quantity },
                        createdAt = order.createdAt,
                        onClick = { onOpenOrder(order.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun OrderCard(
    code: String,
    restaurantName: String,
    status: com.wendel.pedidos.domain.model.OrderStatus,
    total: Double,
    itemCount: Int,
    createdAt: Long,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = code,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                StatusChip(status = status)
            }
            Text(
                text = restaurantName,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = Format.price(total),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "$itemCount items · ${formatDate(createdAt)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.outline,
                )
            }
        }
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("d MMM, HH:mm", Locale("es", "PE")).format(Date(epochMillis))
