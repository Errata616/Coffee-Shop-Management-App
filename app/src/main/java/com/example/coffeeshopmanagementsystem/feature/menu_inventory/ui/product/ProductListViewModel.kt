package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class AvailabilityFilter {
    ALL,
    AVAILABLE_ONLY,
    OUT_OF_STOCK_ONLY
}

data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: String? = null,
    val availabilityFilter: AvailabilityFilter = AvailabilityFilter.ALL,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val deletingProduct: Product? = null,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private data class FilterState(
        val searchQuery: String = "",
        val selectedCategoryId: String? = null,
        val availabilityFilter: AvailabilityFilter = AvailabilityFilter.ALL,
        val isSubmitting: Boolean = false,
        val deletingProduct: Product? = null,
        val errorMessage: String? = null,
        val successMessage: String? = null
    )

    private val filterState = MutableStateFlow(FilterState())

    val uiState: StateFlow<ProductListUiState> = combine(
        productRepository.observeProducts(),
        categoryRepository.observeCategories(),
        filterState
    ) { products, categories, filter ->
        val filtered = products.filter { product ->
            val matchesQuery = filter.searchQuery.isBlank() ||
                product.name.contains(filter.searchQuery.trim(), ignoreCase = true)
            val matchesCategory = filter.selectedCategoryId == null ||
                product.categoryId == filter.selectedCategoryId
            val matchesAvailability = when (filter.availabilityFilter) {
                AvailabilityFilter.ALL -> true
                AvailabilityFilter.AVAILABLE_ONLY -> product.isAvailable
                AvailabilityFilter.OUT_OF_STOCK_ONLY -> !product.isAvailable
            }
            matchesQuery && matchesCategory && matchesAvailability
        }
        ProductListUiState(
            products = filtered,
            categories = categories,
            searchQuery = filter.searchQuery,
            selectedCategoryId = filter.selectedCategoryId,
            availabilityFilter = filter.availabilityFilter,
            isLoading = false,
            isSubmitting = filter.isSubmitting,
            deletingProduct = filter.deletingProduct,
            errorMessage = filter.errorMessage,
            successMessage = filter.successMessage
        )
    }.catch { e ->
        emit(
            ProductListUiState(
                isLoading = false,
                errorMessage = e.message ?: "Không thể tải danh sách món"
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProductListUiState()
    )

    fun onSearchQueryChange(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun onSelectCategory(categoryId: String?) {
        filterState.update { it.copy(selectedCategoryId = categoryId) }
    }

    fun onSelectAvailability(filter: AvailabilityFilter) {
        filterState.update { it.copy(availabilityFilter = filter) }
    }

    fun toggleProductAvailability(product: Product, isAvailable: Boolean) {
        if (product.recipe.isNotEmpty() && isAvailable && !product.isAvailable) {
            filterState.update {
                it.copy(errorMessage = "Món đang gắn công thức sẽ tự bật lại khi bạn nhập đủ nguyên liệu trong kho.")
            }
            return
        }
        viewModelScope.launch {
            productRepository.setProductAvailable(product.productId, isAvailable)
                .onFailure { e ->
                    filterState.update {
                        it.copy(errorMessage = e.message ?: "Không thể cập nhật trạng thái món")
                    }
                }
        }
    }

    fun requestSoftDelete(product: Product) {
        filterState.update { it.copy(deletingProduct = product) }
    }

    fun dismissSoftDelete() {
        filterState.update { it.copy(deletingProduct = null) }
    }

    fun confirmSoftDelete() {
        val target = filterState.value.deletingProduct ?: return
        if (filterState.value.isSubmitting) return

        viewModelScope.launch {
            filterState.update { it.copy(isSubmitting = true, errorMessage = null) }
            productRepository.softDeleteProduct(target.productId)
                .onSuccess {
                    filterState.update {
                        it.copy(
                            isSubmitting = false,
                            deletingProduct = null,
                            successMessage = "Đã ẩn/xóa mềm món ${target.name}"
                        )
                    }
                }
                .onFailure { e ->
                    filterState.update {
                        it.copy(
                            isSubmitting = false,
                            deletingProduct = null,
                            errorMessage = e.message ?: "Xóa món thất bại"
                        )
                    }
                }
        }
    }

    fun clearMessages() {
        filterState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
