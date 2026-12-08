package com.team.cafepos.feature.menu_inventory.data

import com.team.cafepos.core.domain.MenuContract
import com.team.cafepos.core.model.Category
import com.team.cafepos.core.model.Product
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MenuContractImpl @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val productRepository: ProductRepository
) : MenuContract {

    override fun observeActiveCategories(): Flow<List<Category>> {
        return categoryRepository.observeActiveCategories()
    }

    override fun observeAvailableProducts(): Flow<List<Product>> {
        return productRepository.observeAvailableProducts()
    }
}
