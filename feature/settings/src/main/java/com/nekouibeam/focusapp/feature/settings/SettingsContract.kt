package com.nekouibeam.focusapp.feature.settings

sealed interface SettingsUiState {
    data object Idle : SettingsUiState
}

sealed interface SettingsUiEvent {
    data object ResetDatabase : SettingsUiEvent
}

sealed interface SettingsEffect {
    data object DatabaseResetComplete : SettingsEffect
    data class ShowError(val message: String) : SettingsEffect
}
