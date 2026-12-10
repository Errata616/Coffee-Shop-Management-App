package com.example.coffeeshopmanagementsystem.core.utils

sealed interface UiResult<out T> {
    data class Success<T>(val data: T) : UiResult<T>
    data class Error(val message: String) : UiResult<Nothing>
    object Loading : UiResult<Nothing>
}
