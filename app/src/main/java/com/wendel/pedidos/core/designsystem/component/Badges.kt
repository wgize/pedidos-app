package com.wendel.pedidos.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wendel.pedidos.core.common.format.Format

internal val RatingGreen = Color(0xFF1E8E3E)
internal val RatingGreenContainer = Color(0x241E8E3E)

/** Insignia de calificaciÃ³n estilo app de delivery (fondo verde suave + estrella). */
@Composable
fun RatingBadge(rating: Double, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(RatingGreenContainer, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = null,
            tint = RatingGreen,
            modifier = Modifier.padding(0.dp),
        )
        Text(
            text = "%.1f".format(rating),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = RatingGreen,
        )
    }
}

/** Fila compacta "20-30 min Â· $2.000" con envÃ­o gratis resaltado en verde. */
@Composable
fun DeliveryInfoText(
    deliveryTimeMin: Int,
    deliveryTimeMax: Int,
    deliveryFee: Double,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = Format.deliveryTime(deliveryTimeMin, deliveryTimeMax),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("Â·", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
        Text(
            text = Format.deliveryFee(deliveryFee),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = if (Format.isFreeFee(deliveryFee)) RatingGreen else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
