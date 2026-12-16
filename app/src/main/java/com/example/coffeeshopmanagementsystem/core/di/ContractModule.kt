package com.example.coffeeshopmanagementsystem.core.di

import com.example.coffeeshopmanagementsystem.core.domain.*

// Note: Hilt modules can be added here once Hilt dependency is integrated in build.gradle.kts.
// This provides the fake contract implementations for team testing and development from Day 2.
object ContractModuleProvider {
    fun provideMenuContract(): MenuContract = FakeMenuContract()
    fun provideInventoryContract(): InventoryContract = FakeInventoryContract()
    fun providePromotionContract(): PromotionContract = FakePromotionContract()
    fun provideShiftContract(): ShiftContract = FakeShiftContract()
    fun provideNotificationContract(): NotificationContract = FakeNotificationContract()
}
