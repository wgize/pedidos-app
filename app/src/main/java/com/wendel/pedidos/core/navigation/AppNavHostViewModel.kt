package com.wendel.pedidos.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wendel.pedidos.core.common.session.SessionEvent
import com.wendel.pedidos.core.common.session.SessionEventBus
import com.wendel.pedidos.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AppNavHostViewModel @Inject constructor(
    authRepository: AuthRepository,
    sessionEventBus: SessionEventBus,
) : ViewModel() {

    /** Destino inicial resuelto desde la sesión persistida (null = resolviendo). */
    val startDestination: StateFlow<Any?> = authRepository.currentSession
        .map { session -> if (session != null) MainRoute else LoginRoute }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null,
        )

    val sessionEvents = sessionEventBus.events

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
