package com.wendel.pedidos.feature.orders

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Order
import com.wendel.pedidos.domain.usecase.order.CancelOrderUseCase
import com.wendel.pedidos.domain.usecase.order.ObserveOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OrderDetailUiState(
    val isLoading: Boolean = true,
    val order: Order? = null,
)

@HiltViewModel
class OrderDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeOrderUseCase: ObserveOrderUseCase,
    private val cancelOrderUseCase: CancelOrderUseCase,
) : ViewModel() {

    private val orderId: String = checkNotNull(savedStateHandle["orderId"])

    val uiState: StateFlow<OrderDetailUiState> = observeOrderUseCase(orderId)
        .map { order -> OrderDetailUiState(isLoading = false, order = order) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = OrderDetailUiState(),
        )

    fun cancelOrder() {
        viewModelScope.launch { cancelOrderUseCase(orderId) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
