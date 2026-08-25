package com.wendel.pedidos.feature.restaurants

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Cart
import com.wendel.pedidos.domain.model.Product
import com.wendel.pedidos.domain.usecase.cart.AddToCartUseCase
import com.wendel.pedidos.domain.usecase.cart.ObserveCartUseCase
import com.wendel.pedidos.domain.usecase.catalog.GetRestaurantMenuUseCase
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

data class RestaurantDetailUiState(
    val isLoading: Boolean = true,
    val restaurant: com.wendel.pedidos.domain.model.Restaurant? = null,
    val sections: Map<String, List<Product>> = emptyMap(),
    /** Producto que viene de otro restaurante: requiere confirmación para vaciar el carrito. */
    val pendingReplace: Product? = null,
)

@HiltViewModel
class RestaurantDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    getRestaurantMenuUseCase: GetRestaurantMenuUseCase,
    observeCartUseCase: ObserveCartUseCase,
    private val addToCartUseCase: AddToCartUseCase,
) : ViewModel() {

    private val restaurantId: String = checkNotNull(savedStateHandle["restaurantId"])

    private val pendingReplace = MutableStateFlow<Product?>(null)
    private val cart: StateFlow<Cart> = observeCartUseCase().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = Cart(),
    )

    private val _addedToCart = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val addedToCart: SharedFlow<String> = _addedToCart.asSharedFlow()

    val uiState: StateFlow<RestaurantDetailUiState> =
        combine(
            getRestaurantMenuUseCase.observeRestaurant(restaurantId),
            getRestaurantMenuUseCase.observeProducts(restaurantId),
            pendingReplace.asStateFlow(),
        ) { restaurant, products, pending ->
            RestaurantDetailUiState(
                isLoading = false,
                restaurant = restaurant,
                sections = products.groupBy { it.section },
                pendingReplace = pending,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = RestaurantDetailUiState(),
        )

    fun addToCart(product: Product, quantity: Int) {
        val current = cart.value
        val isSameRestaurant = current.restaurantId == null || current.restaurantId == product.restaurantId
        if (isSameRestaurant) {
            doAdd(product, quantity, replaceExisting = false)
        } else {
            pendingReplace.value = product
        }
    }

    fun confirmReplace(product: Product, quantity: Int) {
        pendingReplace.value = null
        doAdd(product, quantity, replaceExisting = true)
    }

    fun dismissReplaceDialog() {
        pendingReplace.value = null
    }

    private fun doAdd(product: Product, quantity: Int, replaceExisting: Boolean) {
        viewModelScope.launch {
            addToCartUseCase(product, quantity, replaceExisting)
            _addedToCart.emit(product.name)
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
