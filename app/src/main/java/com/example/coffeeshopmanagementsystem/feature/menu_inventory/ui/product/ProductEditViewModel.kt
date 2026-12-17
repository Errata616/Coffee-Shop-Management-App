package com.example.coffeeshopmanagementsystem.feature.menu_inventory.ui.product

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.coffeeshopmanagementsystem.core.model.Category
import com.example.coffeeshopmanagementsystem.core.model.Ingredient
import com.example.coffeeshopmanagementsystem.core.model.Product
import com.example.coffeeshopmanagementsystem.core.model.ProductOption
import com.example.coffeeshopmanagementsystem.core.model.ProductSize
import com.example.coffeeshopmanagementsystem.core.model.RecipeItem
import com.example.coffeeshopmanagementsystem.core.model.Topping
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.IngredientRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProductEditUiState(
    val productId: String = "",
    val isEditMode: Boolean = false,
    val name: String = "",
    val categoryId: String = "",
    val basePriceText: String = "",
    val imageUrl: String = "",
    val sizes: List<ProductSize> = emptyList(),
    val toppings: List<Topping> = emptyList(),
    val recipe: List<RecipeItem> = emptyList(),
    val isAvailable: Boolean = true,
    val categories: List<Category> = emptyList(),
    val ingredients: List<Ingredient> = emptyList(),
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val saveSuccess: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class ProductEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository,
    private val ingredientRepository: IngredientRepository
) : ViewModel() {

    private var editingProductId: String? = savedStateHandle.get<String>("productId")
        ?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(
        ProductEditUiState(
            productId = editingProductId ?: "",
            isEditMode = editingProductId != null
        )
    )
    val uiState: StateFlow<ProductEditUiState> = _uiState.asStateFlow()

    init {
        loadReferenceData()
        if (editingProductId != null) {
            loadProduct(editingProductId!!)
        } else {
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun initProduct(productId: String?) {
        val normalized = productId?.takeIf { it.isNotBlank() }
        if (normalized == editingProductId && (_uiState.value.saveSuccess.not())) return
        editingProductId = normalized
        if (normalized != null) {
            _uiState.update {
                it.copy(
                    productId = normalized,
                    isEditMode = true,
                    saveSuccess = false,
                    errorMessage = null
                )
            }
            loadProduct(normalized)
        } else {
            _uiState.update { state ->
                ProductEditUiState(
                    categoryId = state.categories.firstOrNull()?.categoryId ?: "",
                    categories = state.categories,
                    ingredients = state.ingredients,
                    isLoading = false
                )
            }
        }
    }

    private fun loadReferenceData() {
        viewModelScope.launch {
            combine(
                categoryRepository.observeCategories(),
                ingredientRepository.observeIngredients()
            ) { categories, ingredients ->
                categories to ingredients
            }.catch { e ->
                _uiState.update {
                    it.copy(errorMessage = e.message ?: "Không thể tải dữ liệu tham chiếu")
                }
            }.collect { (categories, ingredients) ->
                _uiState.update { state ->
                    val defaultCategory = if (state.categoryId.isBlank()) {
                        categories.firstOrNull()?.categoryId ?: ""
                    } else {
                        state.categoryId
                    }
                    state.copy(
                        categories = categories,
                        ingredients = ingredients,
                        categoryId = defaultCategory
                    )
                }
            }
        }
    }

    private fun loadProduct(productId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            productRepository.getProductById(productId)
                .onSuccess { product ->
                    if (product == null) {
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = "Không tìm thấy món")
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                productId = product.productId,
                                isEditMode = true,
                                name = product.name,
                                categoryId = product.categoryId,
                                basePriceText = product.basePrice.toLong().toString(),
                                imageUrl = product.imageUrl,
                                sizes = product.sizes,
                                toppings = product.toppings,
                                recipe = product.recipe,
                                isAvailable = product.isAvailable,
                                isLoading = false
                            )
                        }
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "Lỗi tải thông tin món")
                    }
                }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value) }
    }

    fun onCategorySelect(categoryId: String) {
        _uiState.update { it.copy(categoryId = categoryId) }
    }

    fun onBasePriceChange(value: String) {
        _uiState.update { it.copy(basePriceText = value) }
    }

    fun onImageUrlChange(value: String) {
        _uiState.update { it.copy(imageUrl = value) }
    }

    fun onAvailabilityChange(value: Boolean) {
        _uiState.update { it.copy(isAvailable = value) }
    }

    fun addSize(name: String, extraPriceText: String) {
        val extraPrice = extraPriceText.toDoubleOrNull()
        if (name.isBlank() || extraPrice == null || extraPrice < 0.0) {
            _uiState.update { it.copy(errorMessage = "Size phải có tên và giá cộng thêm >= 0") }
            return
        }
        val trimmed = name.trim()
        _uiState.update { state ->
            val updated = state.sizes.filterNot { it.name.equals(trimmed, ignoreCase = true) } +
                ProductSize(name = trimmed, extraPrice = extraPrice)
            state.copy(sizes = updated)
        }
    }

    fun removeSize(index: Int) {
        _uiState.update { state ->
            state.copy(sizes = state.sizes.filterIndexed { i, _ -> i != index })
        }
    }

    fun addTopping(name: String, extraPriceText: String) {
        val extraPrice = extraPriceText.toDoubleOrNull()
        if (name.isBlank() || extraPrice == null || extraPrice < 0.0) {
            _uiState.update { it.copy(errorMessage = "Topping phải có tên và giá cộng thêm >= 0") }
            return
        }
        val trimmed = name.trim()
        _uiState.update { state ->
            val updated = state.toppings.filterNot { it.name.equals(trimmed, ignoreCase = true) } +
                Topping(name = trimmed, extraPrice = extraPrice)
            state.copy(toppings = updated)
        }
    }

    fun removeTopping(index: Int) {
        _uiState.update { state ->
            state.copy(toppings = state.toppings.filterIndexed { i, _ -> i != index })
        }
    }

    fun addOrUpdateRecipeItem(ingredient: Ingredient, quantityText: String) {
        val quantity = quantityText.toDoubleOrNull()
        if (quantity == null || quantity <= 0.0) {
            _uiState.update { it.copy(errorMessage = "Định lượng nguyên liệu phải > 0") }
            return
        }
        _uiState.update { state ->
            val updated = state.recipe.filterNot { it.ingredientId == ingredient.ingredientId } +
                RecipeItem(
                    ingredientId = ingredient.ingredientId,
                    quantityRequired = quantity
                )
            state.copy(recipe = updated)
        }
    }

    fun removeRecipeItem(index: Int) {
        _uiState.update { state ->
            state.copy(recipe = state.recipe.filterIndexed { i, _ -> i != index })
        }
    }

    fun saveProduct() {
        val state = _uiState.value
        if (state.isSubmitting) return

        val basePrice = state.basePriceText.toDoubleOrNull()
        if (state.name.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng nhập tên món") }
            return
        }
        if (state.categoryId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Vui lòng chọn danh mục") }
            return
        }
        if (basePrice == null || basePrice < 0.0) {
            _uiState.update { it.copy(errorMessage = "Giá gốc phải là số >= 0") }
            return
        }

        val product = Product(
            productId = state.productId,
            name = state.name.trim(),
            categoryId = state.categoryId,
            basePrice = basePrice,
            imageUrl = state.imageUrl.trim(),
            sizes = state.sizes,
            toppings = state.toppings,
            recipe = state.recipe,
            isAvailable = state.isAvailable,
            isDeleted = false
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            productRepository.saveProduct(product)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, saveSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "Lưu món thất bại"
                        )
                    }
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}
