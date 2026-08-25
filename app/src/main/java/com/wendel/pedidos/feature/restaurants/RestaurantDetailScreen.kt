package com.wendel.pedidos.feature.restaurants

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.wendel.pedidos.core.common.format.Format
import com.wendel.pedidos.core.designsystem.component.DeliveryInfoText
import com.wendel.pedidos.core.designsystem.component.PedidosButton
import com.wendel.pedidos.core.designsystem.component.ProductCard
import com.wendel.pedidos.core.designsystem.component.RatingBadge
import com.wendel.pedidos.core.designsystem.component.ShimmerRestaurantItem
import com.wendel.pedidos.domain.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurantDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RestaurantDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedProduct by remember { mutableStateOf<Product?>(null) }
    var quantity by remember { mutableIntStateOf(1) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.addedToCart.collect { name ->
            snackbarHostState.showSnackbar("$name se agregó al carrito 🛒")
        }
    }

    LaunchedEffect(selectedProduct) {
        if (selectedProduct != null) quantity = 1
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding)) {
            item {
                Box {
                    AsyncImage(
                        model = state.restaurant?.coverUrl,
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentScale = ContentScale.Crop,
                    )
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, MaterialTheme.colorScheme.background),
                                ),
                            ),
                    )
                    Surface(
                        modifier = Modifier
                            .statusBarsPadding()
                            .padding(12.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    }
                }
            }

            val restaurant = state.restaurant
            if (state.isLoading) {
                items(5) { ShimmerRestaurantItem(Modifier.padding(16.dp)) }
            } else if (restaurant != null) {
                item {
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        Text(
                            text = restaurant.name,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            RatingBadge(rating = restaurant.rating)
                            DeliveryInfoText(
                                deliveryTimeMin = restaurant.deliveryTimeMin,
                                deliveryTimeMax = restaurant.deliveryTimeMax,
                                deliveryFee = restaurant.deliveryFee,
                            )
                            Text(
                                text = Format.distance(restaurant.distanceKm),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (restaurant.categoryLabels.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = restaurant.categoryLabels.joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }

                state.sections.forEach { (section, products) ->
                    item(key = "header-$section") {
                        Text(
                            text = section,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    items(products.size, key = { products[it].id }) { index ->
                        ProductCard(
                            product = products[index],
                            onClick = { selectedProduct = products[index] },
                        )
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    selectedProduct?.let { product ->
        ModalBottomSheet(
            onDismissRequest = { selectedProduct = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        ) {
            ProductSheetContent(
                product = product,
                quantity = quantity,
                onQuantityChange = { quantity = it },
                onAdd = {
                    viewModel.addToCart(product, quantity)
                    selectedProduct = null
                },
            )
        }
    }

    state.pendingReplace?.let { product ->
        AlertDialog(
            onDismissRequest = viewModel::dismissReplaceDialog,
            title = { Text("¿Vaciar el carrito?") },
            text = {
                Text("Ya tienes productos de otro restaurante. Para agregar \"${product.name}\" primero debemos vaciar tu carrito.")
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.confirmReplace(product, quantity)
                    selectedProduct = null
                }) { Text("Vaciar y agregar") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissReplaceDialog) { Text("Cancelar") }
            },
        )
    }
}

@Composable
private fun ProductSheetContent(
    product: Product,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    onAdd: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp),
            contentScale = ContentScale.Crop,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = product.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = Format.price(product.price),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (quantity > 1) onQuantityChange(quantity - 1) },
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(Icons.Filled.Remove, contentDescription = "Quitar")
                        }
                        Text(
                            text = quantity.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        IconButton(
                            onClick = { onQuantityChange(quantity + 1) },
                            modifier = Modifier.size(38.dp),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Agregar")
                        }
                    }
                }
            }
            PedidosButton(
                text = "Agregar · ${Format.price(product.price * quantity)}",
                onClick = onAdd,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
