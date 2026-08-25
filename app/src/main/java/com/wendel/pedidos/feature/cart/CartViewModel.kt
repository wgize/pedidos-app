package com.wendel.pedidos.feature.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.usecase.cart.ChangeCartItemQuantityUseCase
import com.wendel.pedidos.domain.usecase.cart.ObserveCartUseCase
import com.wendel.pedidos.domain.usecase.cart.RemoveFromCartUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    observeCartUseCase: ObserveCartUseCase,
    private val changeQuantityUseCase: ChangeCartItemQuantityUseCase,
    private val removeFromCartUseCase: RemoveFromCartUseCase,
) : ViewModel() {

    val cart: StateFlow<Cart> = observeCartUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = Cart(),
        )

    fun onIncrement(productId: String) {
        viewModelScope.launch { changeQuantityUseCase(productId, +1) }
    }

    fun onDecrement(productId: String) {
        viewModelScope.launch { changeQuantityUseCase(productId, -1) }
    }

    fun onRemove(productId: String) {
        viewModelScope.launch { removeFromCartUseCase(productId) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
