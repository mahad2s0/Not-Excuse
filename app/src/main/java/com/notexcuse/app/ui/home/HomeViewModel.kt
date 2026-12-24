package com.notexcuse.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.notexcuse.app.core.PermissionChecker
import com.notexcuse.app.core.PermissionStatusSnapshot
import com.notexcuse.app.core.TimeProvider
import com.notexcuse.app.domain.model.AppStatus
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.domain.model.UserPreferences
import com.notexcuse.app.domain.repository.NotExcuseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class HomeUiState(
    val apps: List<ControlledAppState> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val permissions: PermissionStatusSnapshot = PermissionStatusSnapshot(false, false, false, false, false, false),
    val isFriday: Boolean = false,
    val todayDateIso: String = "",
    val activeCount: Int = 0,
    val lockedCount: Int = 0,
    val emergencyCount: Int = 0,
    val tick: Long = 0L,
    val isLoading: Boolean = true
)

class HomeViewModel(
    private val repository: NotExcuseRepository,
    private val permissionChecker: PermissionChecker,
    private val timeProvider: TimeProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val tickFlow = MutableStateFlow(0L)

    init {
        viewModelScope.launch {
            repository.performMidnightResetIfNeeded()
            repository.checkAndLogTimeTampering()
        }

        viewModelScope.launch {
            while (isActive) {
                delay(1_000L)
                repository.refreshCurrentDate()
                tickFlow.value += 1L
            }
        }

        viewModelScope.launch {
            combine(
                repository.observeControlledAppsToday(),
                repository.observePreferences(),
                tickFlow
            ) { _, prefs, tick ->
                // Re-evaluate live countdowns against current monotonic clock each second
                val freshApps = repository.getControlledAppsSnapshot()
                HomeUiState(
                    apps = freshApps.sortedByDescending {
                        when (it.status) {
                            AppStatus.EMERGENCY -> 3
                            AppStatus.LOCKED -> 2
                            AppStatus.WARNING -> 1
                            AppStatus.ACTIVE -> 0
                        }
                    },
                    preferences = prefs,
                    permissions = permissionChecker.snapshot(),
                    isFriday = timeProvider.isFriday(),
                    todayDateIso = timeProvider.currentDateIso(),
                    activeCount = freshApps.count { it.status == AppStatus.ACTIVE || it.status == AppStatus.WARNING },
                    lockedCount = freshApps.count { it.status == AppStatus.LOCKED },
                    emergencyCount = freshApps.count { it.status == AppStatus.EMERGENCY },
                    tick = tick,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun resyncClockAnchor() {
        viewModelScope.launch {
            repository.acknowledgeAndResyncClockAnchor()
        }
    }

    companion object {
        fun factory(
            repository: NotExcuseRepository,
            permissionChecker: PermissionChecker,
            timeProvider: TimeProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(repository, permissionChecker, timeProvider) as T
            }
        }
    }
}
