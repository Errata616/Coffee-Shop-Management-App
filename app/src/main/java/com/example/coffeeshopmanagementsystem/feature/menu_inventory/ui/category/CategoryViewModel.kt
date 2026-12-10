package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val editingCategory: Category? = null,
    val showEditDialog: Boolean = false,
    val deletingCategory: Category? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CategoryUiState())
    val uiState: StateFlow<CategoryUiState> = _uiState.asStateFlow()

    init {
        observeCategories()
    }

    private fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.observeCategories()
                .catch { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Không thể tải danh sách danh mục"
                        )
                    }
                }
                .collect { list ->
                    _uiState.update { it.copy(categories = list, isLoading = false) }
                }
        }
    }

    fun openAddDialog() {
        val nextSortOrder = (_uiState.value.categories.maxOfOrNull { it.sortOrder } ?: 0) + 1
        _uiState.update {
            it.copy(
                editingCategory = Category(sortOrder = nextSortOrder, isActive = true),
                showEditDialog = true
            )
        }
    }

    fun openEditDialog(category: Category) {
        _uiState.update { it.copy(editingCategory = category, showEditDialog = true) }
    }

    fun dismissEditDialog() {
        _uiState.update { it.copy(editingCategory = null, showEditDialog = false) }
    }

    fun saveCategory(name: String, sortOrderText: String, isActive: Boolean) {
        if (_uiState.value.isSubmitting) return
        val sortOrder = sortOrderText.toIntOrNull()
        if (name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên danh mục") }
            return
        }
        if (sortOrder == null || sortOrder < 0) {
            _uiState.update { it.copy(errorMessage = "Thứ tự hiển thị phải là số >= 0") }
            return
        }

        val current = _uiState.value.editingCategory ?: Category()
        val updated = current.copy(
            name = name.trim(),
            sortOrder = sortOrder,
            isActive = isActive
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            categoryRepository.saveCategory(updated)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            showEditDialog = false,
                            editingCategory = null,
                            successMessage = "Đã lưu danh mục"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "Lưu danh mục thất bại"
                        )
                    }
                }
        }
    }

    fun toggleCategoryActive(category: Category, isActive: Boolean) {
        viewModelScope.launch {
            categoryRepository.setCategoryActive(category.categoryId, isActive)
                .onFailure { e ->
                    _uiState.update {
                        it.copy(errorMessage = e.message ?: "Không thể cập nhật trạng thái")
                    }
                }
        }
    }

    fun requestDelete(category: Category) {
        _uiState.update { it.copy(deletingCategory = category) }
    }

    fun dismissDelete() {
        _uiState.update { it.copy(deletingCategory = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.deletingCategory ?: return
        if (_uiState.value.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            categoryRepository.deleteCategory(target.categoryId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            deletingCategory = null,
                            successMessage = "Đã xóa danh mục ${target.name}"
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            deletingCategory = null,
                            errorMessage = e.message ?: "Không thể xóa danh mục"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
