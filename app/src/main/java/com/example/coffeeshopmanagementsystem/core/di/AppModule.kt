package com.example.coffeeshopmanagementsystem.core.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.coffeeshopmanagementsystem.core.domain.InventoryContract
import com.example.coffeeshopmanagementsystem.core.domain.MenuContract
import com.example.coffeeshopmanagementsystem.core.domain.NotificationContract
import com.example.coffeeshopmanagementsystem.core.domain.PromotionContract
import com.example.coffeeshopmanagementsystem.core.domain.ShiftContract
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.CategoryRepositoryImpl
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.IngredientRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.IngredientRepositoryImpl
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.InventoryContractImpl
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.MenuContractImpl
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.ProductRepositoryImpl
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.StockLogRepository
import com.example.coffeeshopmanagementsystem.feature.menu_inventory.data.StockLogRepositoryImpl
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.PromotionRepository
import com.example.coffeeshopmanagementsystem.feature.shift_analytics.repository.ShiftRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(impl: CategoryRepositoryImpl): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(impl: ProductRepositoryImpl): ProductRepository

    @Binds
    @Singleton
    abstract fun bindIngredientRepository(impl: IngredientRepositoryImpl): IngredientRepository

    @Binds
    @Singleton
    abstract fun bindStockLogRepository(impl: StockLogRepositoryImpl): StockLogRepository

    @Binds
    @Singleton
    abstract fun bindInventoryContract(impl: InventoryContractImpl): InventoryContract

    @Binds
    @Singleton
    abstract fun bindMenuContract(impl: MenuContractImpl): MenuContract

    @Binds
    @Singleton
    abstract fun bindPromotionContract(impl: PromotionRepository): PromotionContract

    @Binds
    @Singleton
    abstract fun bindShiftContract(impl: ShiftRepository): ShiftContract
}

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun provideNotificationContract(): NotificationContract = object : NotificationContract {
        override suspend fun sendNotification(
            targetRole: String,
            type: String,
            title: String,
            message: String
        ): Result<Unit> {
            return Result.success(Unit)
        }
    }
}
