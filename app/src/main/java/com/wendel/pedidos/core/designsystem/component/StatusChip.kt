package com.wendel.pedidos.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wendel.pedidos.domain.model.OrderStatus

private fun statusColor(status: OrderStatus): Color = when (status) {
    OrderStatus.PENDING -> Color(0xFF7B7B7B)
    OrderStatus.ACCEPTED -> Color(0xFF1565C0)
    OrderStatus.PREPARING -> Color(0xFFE65100)
    OrderStatus.READY -> Color(0xFF00838F)
    OrderStatus.ASSIGNED -> Color(0xFF6A1B9A)
    OrderStatus.PICKED_UP -> Color(0xFF283593)
    OrderStatus.ON_THE_WAY -> Color(0xFFB26A00)
    OrderStatus.DELIVERED -> Color(0xFF1E8E3E)
    OrderStatus.CANCELLED -> Color(0xFFC62828)
}

@Composable
fun StatusChip(status: OrderStatus, modifier: Modifier = Modifier) {
    val color = statusColor(status)
    Text(
        text = status.label,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = color,
        modifier = modifier
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}
