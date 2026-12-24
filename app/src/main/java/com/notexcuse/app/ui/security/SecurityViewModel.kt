package com.notexcuse.app.ui.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.notexcuse.app.core.PermissionChecker
import com.notexcuse.app.core.PermissionStatusSnapshot
import com.notexcuse.app.domain.model.SecurityLogRecord
import com.notexcuse.app.domain.model.UserPreferences
import com.notexcuse.app.domain.repository.NotExcuseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class SecurityUiState(
    val permissions: PermissionStatusSnapshot = PermissionStatusSnapshot(false, false, false, false, false, false),
    val preferences: UserPreferences = UserPreferences(),
    val logs: List<SecurityLogRecord> = emptyList()
)

class SecurityViewModel(
    private val repository: NotExcuseRepository,
    private val permissionChecker: PermissionChecker
) : ViewModel() {

    private val _uiState = MutableStateFlow(SecurityUiState(permissions = permissionChecker.snapshot()))
    val uiState: StateFlow<SecurityUiState> = _uiState.asStateFlow()

    private val refreshTick = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            combine(
                repository.observeSecurityLogs(),
                repository.observePreferences(),
                refreshTick
            ) { logs, prefs, _ ->
                SecurityUiState(
                    permissions = permissionChecker.snapshot(),
                    preferences = prefs,
                    logs = logs
                )
            }.collect { _uiState.value = it }
        }
    }

    fun refreshPermissions() {
        refreshTick.value += 1L
    }

    fun acceptAccessibilityDisclosure() {
        viewModelScope.launch { repository.acceptAccessibilityDisclosure() }
    }

    fun setDeviceOwnerSuspensionEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.updateDeviceOwnerSuspensionEnabled(enabled) }
    }

    fun resyncClockAnchor() {
        viewModelScope.launch { repository.acknowledgeAndResyncClockAnchor() }
    }

    companion object {
        fun factory(
            repository: NotExcuseRepository,
            permissionChecker: PermissionChecker
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SecurityViewModel(repository, permissionChecker) as T
            }
        }
    }
}
