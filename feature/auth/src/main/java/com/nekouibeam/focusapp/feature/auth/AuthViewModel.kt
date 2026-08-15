package com.nekouibeam.focusapp.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nekouibeam.focusapp.core.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    fun register(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            sessionRepository.register(name)
        }
    }
}
