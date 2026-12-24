package com.notexcuse.app.ui.myapps

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.notexcuse.app.core.InstalledAppInfo
import com.notexcuse.app.core.InstalledAppsProvider
import com.notexcuse.app.core.TimeProvider
import com.notexcuse.app.domain.model.ActionResult
import com.notexcuse.app.domain.model.ControlledAppState
import com.notexcuse.app.domain.repository.NotExcuseRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class MyAppsUiState(
    val unconfiguredApps: List<InstalledAppInfo> = emptyList(),
    val configuredApps: List<ControlledAppState> = emptyList(),
    val searchQuery: String = "",
    val isFriday: Boolean = false,
    val timeTamperDetected: Boolean = false,
    val statusMessage: String? = null,
    val isError: Boolean = false,
    val isLoading: Boolean = true
)

class MyAppsViewModel(
    private val repository: NotExcuseRepository,
    private val installedAppsProvider: InstalledAppsProvider,
    private val timeProvider: TimeProvider
) : ViewModel() {

    private val _uiState = MutableStateFlow(MyAppsUiState())
    val uiState: StateFlow<MyAppsUiState> = _uiState.asStateFlow()

    private val allInstalledFlow = MutableStateFlow<List<InstalledAppInfo>>(emptyList())
    private val searchQueryFlow = MutableStateFlow("")
    private val feedbackFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    init {
        refreshInstalledApps()

        viewModelScope.launch {
            combine(
                allInstalledFlow,
                repository.observeControlledAppsToday(),
                repository.observePreferences(),
                searchQueryFlow,
                feedbackFlow
            ) { installed, configured, prefs, query, feedback ->
                val configuredPkgs = configured.map { it.config.packageName }.toSet()
                val trimmed = query.trim().lowercase()

                val filteredUnconfigured = installed
                    .filter { it.packageName !in configuredPkgs }
                    .filter { trimmed.isBlank() || it.appName.lowercase().contains(trimmed) }

                val filteredConfigured = configured
                    .filter { trimmed.isBlank() || it.config.appName.lowercase().contains(trimmed) }

                MyAppsUiState(
                    unconfiguredApps = filteredUnconfigured,
                    configuredApps = filteredConfigured,
                    searchQuery = query,
                    isFriday = timeProvider.isFriday(),
                    timeTamperDetected = prefs.timeTamperDetected,
                    statusMessage = feedback.first,
                    isError = feedback.second,
                    isLoading = false
                )
            }.collect { _uiState.value = it }
        }
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            val apps = withContext(Dispatchers.IO) { installedAppsProvider.loadLaunchableApps() }
            allInstalledFlow.value = apps
        }
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun configureApp(
        app: InstalledAppInfo,
        dailyLimitMinutes: Int,
        emergencyDurationMinutes: Int
    ) {
        viewModelScope.launch {
            when (val result = repository.configureNewApp(
                packageName = app.packageName,
                appName = app.appName,
                dailyLimitMinutes = dailyLimitMinutes,
                emergencyDurationMinutes = emergencyDurationMinutes
            )) {
                is ActionResult.Success -> feedbackFlow.value = result.message to false
                is ActionResult.Error -> feedbackFlow.value = result.message to true
            }
        }
    }

    fun modifyLimitOnFriday(packageName: String, newLimitMinutes: Int) {
        viewModelScope.launch {
            when (val result = repository.modifyDailyLimitOnFriday(packageName, newLimitMinutes)) {
                is ActionResult.Success -> feedbackFlow.value = result.message to false
                is ActionResult.Error -> feedbackFlow.value = result.message to true
            }
        }
    }

    fun clearFeedback() {
        feedbackFlow.value = null to false
    }

    companion object {
        fun factory(
            repository: NotExcuseRepository,
            installedAppsProvider: InstalledAppsProvider,
            timeProvider: TimeProvider
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MyAppsViewModel(repository, installedAppsProvider, timeProvider) as T
            }
        }
    }
}
