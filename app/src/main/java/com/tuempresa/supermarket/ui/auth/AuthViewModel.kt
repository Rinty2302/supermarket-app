package com.tuempresa.supermarket.ui.auth

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor() : ViewModel() {

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _userRole = MutableStateFlow<String?>(null)
    val userRole: StateFlow<String?> = _userRole

    private val ADMIN_PIN = "1234567"
    private val EMPLOYEE_PIN = "0000"

    fun login(pin: String): Boolean {
        return when (pin) {
            ADMIN_PIN -> {
                _userRole.value = "ADMIN"
                _isLoggedIn.value = true
                true
            }
            EMPLOYEE_PIN -> {
                _userRole.value = "EMPLOYEE"
                _isLoggedIn.value = true
                true
            }
            else -> false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
        _userRole.value = null
    }
}
