package com.wendel.pedidos.feature.home

import com.wendel.pedidos.core.common.Resource
import com.wendel.pedidos.domain.model.Category
import com.wendel.pedidos.domain.model.Restaurant
import com.wendel.pedidos.domain.repository.AuthRepository
import com.wendel.pedidos.domain.usecase.catalog.GetCategoriesUseCase
import com.wendel.pedidos.domain.usecase.catalog.GetRestaurantsUseCase
import com.wendel.pedidos.domain.usecase.catalog.RefreshCatalogUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val userName: String = "",
    val searchQuery: String = "",
    val categories: List<Category> = emptyList(),
    val restaurants: List<Restaurant> = emptyList(),
) {
    val filteredRestaurants: List<Restaurant>
        get() = if (searchQuery.isBlank()) {
            restaurants
        } else {
            restaurants.filter { restaurant ->
                restaurant.name.contains(searchQuery, ignoreCase = true) ||
                    restaurant.categoryLabels.any { it.contains(searchQuery, ignoreCase = true) }
            }
        }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    getRestaurantsUseCase: GetRestaurantsUseCase,
    getCategoriesUseCase: GetCategoriesUseCase,
    authRepository: AuthRepository,
    private val refreshCatalogUseCase: RefreshCatalogUseCase,
) : ViewModel() {

    private val refreshStatus = MutableStateFlow<Resource<Unit>>(Resource.Loading)
    private val searchQuery = MutableStateFlow("")

    val uiState: StateFlow<HomeUiState> =
        combine(
            getRestaurantsUseCase(),
            getCategoriesUseCase(),
            authRepository.currentSession,
            refreshStatus.asStateFlow(),
            searchQuery.asStateFlow(),
        ) { restaurants, categories, session, status, query ->
            HomeUiState(
                isLoading = status is Resource.Loading && restaurants.isEmpty(),
                errorMessage = (status as? Resource.Error)?.message.takeIf { restaurants.isEmpty() },
                userName = session?.user?.fullName.orEmpty(),
                searchQuery = query,
                categories = categories,
                restaurants = restaurants,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HomeUiState(),
        )

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            refreshStatus.value = Resource.Loading
            refreshStatus.value = refreshCatalogUseCase()
        }
    }

    fun onSearchChange(query: String) {
        searchQuery.value = query
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
