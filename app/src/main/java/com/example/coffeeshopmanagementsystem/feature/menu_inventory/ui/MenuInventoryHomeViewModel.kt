package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.MenuInventorySeeder
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MenuInventoryHomeUiState(
    val isSeeding: Boolean = false,
    val message: String? = null
)

@HiltViewModel
class MenuInventoryHomeViewModel @Inject constructor(
    private val seeder: MenuInventorySeeder,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuInventoryHomeUiState())
    val uiState: StateFlow<MenuInventoryHomeUiState> = _uiState.asStateFlow()

    fun seedSampleData() {
        if (_uiState.value.isSeeding) return
        val actorId = firebaseAuth.currentUser?.uid ?: "admin-seed"
        viewModelScope.launch {
            _uiState.update { it.copy(isSeeding = true, message = null) }
            seeder.seedSampleMenuAndInventory(actorId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSeeding = false,
                            message = "Đã nạp 4 danh mục, 8 nguyên liệu và 6 món mẫu lên Firestore."
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSeeding = false,
                            message = "Lỗi nạp dữ liệu mẫu: ${e.message ?: "Không xác định"}"
                        )
                    }
                }
        }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
