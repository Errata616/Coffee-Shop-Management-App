package com.example.coffeeshopmanagementsystem.feature.auth_order.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.User
import com.example.coffeeshopmanagementsystem.feature.auth_order.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val loggedInUser: User? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState

    fun login(
        emailInput: String,
        passwordInput: String,
        onSuccess: (User) -> Unit
    ) {
        val email = emailInput.trim()
        val password = passwordInput.trim()

        if (email.isBlank() || password.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Vui lòng nhập đầy đủ email và mật khẩu!"
            )
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = authRepository.signIn(email, password)
            result.onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loggedInUser = user,
                    errorMessage = null
                )
                onSuccess(user)
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loggedInUser = null,
                    errorMessage = exception.localizedMessage ?: "Đăng nhập thất bại."
                )
            }
        }
    }

    fun signUp(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        role: String = "STAFF",
        onSuccess: (User) -> Unit
    ) {
        val nameInput = fullName.trim()
        val emailInput = email.trim()
        val phoneInput = phone.trim()
        val passwordInput = password.trim()

        if (nameInput.isBlank() || emailInput.isBlank() || phoneInput.isBlank() || passwordInput.isBlank()) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Vui lòng nhập đầy đủ tên, email, sđt và mật khẩu!"
            )
            return
        }

        if (passwordInput.length < 6) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Mật khẩu phải có ít nhất 6 ký tự!"
            )
            return
        }

        _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

        viewModelScope.launch {
            val result = authRepository.signUp(nameInput, emailInput, phoneInput, passwordInput, role)
            result.onSuccess { user ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loggedInUser = user,
                    errorMessage = null
                )
                onSuccess(user)
            }.onFailure { exception ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    loggedInUser = null,
                    errorMessage = exception.localizedMessage ?: "Đăng ký thất bại."
                )
            }
        }
    }

    fun signOut(onSuccess: () -> Unit) {
        viewModelScope.launch {
            authRepository.signOut()
                .onSuccess {
                    _uiState.value = LoginUiState()
                    onSuccess()
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        errorMessage = exception.localizedMessage ?: "Đăng xuất thất bại."
                    )
                }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }
}
