package com.wendel.pedidos.feature.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.model.DeliveryAddress
import com.wendel.pedidos.domain.model.PaymentMethod
import com.wendel.pedidos.domain.model.PlaceOrderRequest
import com.wendel.pedidos.domain.model.PlaceOrderResult
import com.wendel.pedidos.domain.usecase.cart.ObserveCartUseCase
import com.wendel.pedidos.domain.usecase.order.PlaceOrderUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CheckoutUiState(
    val cart: Cart = Cart(),
    val addresses: List<DeliveryAddress> = emptyList(),
    val selectedAddressId: String = "",
    val selectedPayment: PaymentMethod = PaymentMethod.CASH,
    val isPlacing: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    observeCartUseCase: ObserveCartUseCase,
    private val placeOrderUseCase: PlaceOrderUseCase,
) : ViewModel() {

    /** TODO(Fase backend): traer direcciones guardadas del usuario por API. */
    private val mockAddresses = listOf(
        DeliveryAddress("casa", "Casa", "Jr. Cusco 305, Dpto 201, Bellavista"),
        DeliveryAddress("trabajo", "Trabajo", "Av. Perú 1150, Centro Cívico"),
        DeliveryAddress("otro", "Casa de la abuela", "Psje. Los Cedros 145, Micaela Bastidas"),
    )

    private val selectedAddressId = MutableStateFlow(mockAddresses.first().id)
    private val selectedPayment = MutableStateFlow(PaymentMethod.CASH)
    private val isPlacing = MutableStateFlow(false)

    private val _orderPlaced = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val orderPlaced: SharedFlow<String> = _orderPlaced.asSharedFlow()

    val uiState: StateFlow<CheckoutUiState> = combine(
        observeCartUseCase(),
        selectedAddressId.asStateFlow(),
        selectedPayment.asStateFlow(),
        isPlacing.asStateFlow(),
    ) { cart, addressId, payment, placing ->
        CheckoutUiState(
            cart = cart,
            addresses = mockAddresses,
            selectedAddressId = addressId,
            selectedPayment = payment,
            isPlacing = placing,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = CheckoutUiState(addresses = mockAddresses, selectedAddressId = mockAddresses.first().id),
    )

    fun selectAddress(id: String) {
        selectedAddressId.value = id
    }

    fun selectPayment(method: PaymentMethod) {
        if (method.available) {
            selectedPayment.value = method
        }
    }

    fun placeOrder() {
        val state = uiState.value
        if (state.isPlacing || state.cart.isEmpty) return
        val address = state.addresses.firstOrNull { it.id == state.selectedAddressId } ?: return
        viewModelScope.launch {
            isPlacing.value = true
            val result = placeOrderUseCase(
                PlaceOrderRequest(
                    restaurantId = state.cart.restaurantId.orEmpty(),
                    restaurantName = state.cart.restaurantName,
                    items = state.cart.items,
                    subtotal = state.cart.subtotal,
                    deliveryFee = state.cart.deliveryFee,
                    total = state.cart.total,
                    address = address,
                    paymentMethod = state.selectedPayment,
                ),
            )
            isPlacing.value = false
            when (result) {
                is PlaceOrderResult.Success -> _orderPlaced.emit(result.order.id)
                is PlaceOrderResult.Error -> Unit // el botón muestra reintento; simple por ahora
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
