package com.example.price_plot.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.price_plot.data.local.SessionManager
import com.example.price_plot.data.model.LoginRequest
import com.example.price_plot.data.model.RegisterRequest
import com.example.price_plot.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.work.WorkManager
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException

sealed class AuthState {
    object Idle    : AuthState()
    object Loading : AuthState()
    data class Success(val token: String, val userId: Int, val username: String, val email: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val sessionManager = SessionManager(application)
    private val api = RetrofitClient.api

    private val _state = MutableStateFlow<AuthState>(AuthState.Idle)
    val state: StateFlow<AuthState> = _state
    val signedOut = sessionManager.signedOut

    // Check if already logged in
    fun checkSession(onLoggedIn: () -> Unit, onNotLoggedIn: () -> Unit) {
        viewModelScope.launch {
            val token = sessionManager.authToken.first()
            if (token.isNullOrBlank()) {
                onNotLoggedIn()
                return@launch
            }
            // A different laptop has a separate user database. Only a definitive
            // rejection should discard the saved session, never a USB timeout.
            val rejected = try {
                withTimeoutOrNull(4000) { api.getCart(token).code() == 401 } == true
            } catch (_: IOException) {
                false
            }
            if (rejected) {
                sessionManager.clearSession()
                onNotLoggedIn()
            } else onLoggedIn()
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("Email and password are required")
            return
        }
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = api.login(LoginRequest(email.trim(), password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val d = body.data
                        sessionManager.saveSession(d.authToken, d.userId, d.username, d.email)
                        _state.value = AuthState.Success(d.authToken, d.userId, d.username, d.email)
                    } else {
                        _state.value = AuthState.Error(body?.error ?: "Login failed")
                    }
                } else {
                    _state.value = AuthState.Error("Server error (${response.code()})")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Network error: ${e.message}")
            }
        }
    }

    fun register(username: String, email: String, password: String) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            _state.value = AuthState.Error("All fields are required")
            return
        }
        viewModelScope.launch {
            _state.value = AuthState.Loading
            try {
                val response = api.register(RegisterRequest(username.trim(), email.trim(), password))
                if (response.isSuccessful) {
                    val body = response.body()
                    if (body?.success == true && body.data != null) {
                        val d = body.data
                        sessionManager.saveSession(d.authToken, d.userId, d.username, d.email)
                        _state.value = AuthState.Success(d.authToken, d.userId, d.username, d.email)
                    } else {
                        _state.value = AuthState.Error(body?.error ?: "Registration failed")
                    }
                } else if (response.code() == 409) {
                    _state.value = AuthState.Error(
                        "Email or username already in use. Sign in if this is your account, or try a different email or username."
                    )
                } else {
                    _state.value = AuthState.Error("Server error (${response.code()})")
                }
            } catch (e: Exception) {
                _state.value = AuthState.Error("Network error: ${e.message}")
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            val token = sessionManager.clearSession()
            _state.value = AuthState.Idle
            WorkManager.getInstance(getApplication<Application>()).cancelUniqueWork("price_check")
            if (!token.isNullOrBlank()) {
                try {
                    withTimeoutOrNull(5000) { api.logout(token) }
                } catch (_: IOException) {
                    // The device is already signed out, even if the server is offline.
                }
            }
        }
    }

    fun resetState() { _state.value = AuthState.Idle }
}
