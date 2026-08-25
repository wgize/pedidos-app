package com.wendel.pedidos.feature.orders

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.usecase.order.ObserveOrdersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class OrdersUiState(
    val isLoading: Boolean = true,
    val orders: List<Order> = emptyList(),
)

@HiltViewModel
class OrdersViewModel @Inject constructor(
    observeOrdersUseCase: ObserveOrdersUseCase,
) : ViewModel() {

    val uiState: StateFlow<OrdersUiState> = observeOrdersUseCase()
        .map { orders -> OrdersUiState(isLoading = false, orders = orders) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = OrdersUiState(),
        )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
