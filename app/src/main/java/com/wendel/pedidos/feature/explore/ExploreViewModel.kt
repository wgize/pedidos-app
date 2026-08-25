package com.wendel.pedidos.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.domain.model.Restaurant
import com.wendel.pedidos.domain.usecase.catalog.GetRestaurantsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ExploreUiState(
    val query: String = "",
    val isLoading: Boolean = true,
    val restaurants: List<Restaurant> = emptyList(),
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    getRestaurantsUseCase: GetRestaurantsUseCase,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<ExploreUiState> =
        combine(getRestaurantsUseCase(), query) { restaurants, q ->
            val suggestions = restaurants.filter { it.promoted }.ifEmpty { restaurants.take(5) }
            val filtered = if (q.isBlank()) {
                suggestions
            } else {
                restaurants.filter { restaurant ->
                    restaurant.name.contains(q, ignoreCase = true) ||
                        restaurant.categoryLabels.any { it.contains(q, ignoreCase = true) }
                }
            }
            ExploreUiState(query = q, isLoading = false, restaurants = filtered)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ExploreUiState(),
        )

    fun onQueryChange(value: String) {
        query.value = value
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
