package com.example.coffeeshopmanagementsystem.feature.kitchen_payment.data

internal object KitchenPaymentConstants {
    // Firestore Collection Names (Section 4 - PROJECT_RULES.md)
    const val COLLECTION_ORDERS = "orders"
    const val COLLECTION_ORDER_ITEMS = "order_items"
    const val COLLECTION_TABLES = "tables"

    // Order Status
    const val ORDER_STATUS_OPEN = "OPEN"
    const val ORDER_STATUS_PAID = "PAID"
    const val ORDER_STATUS_CANCELLED = "CANCELLED"

    // Order Type
    const val ORDER_TYPE_DINE_IN = "DINE_IN"
    const val ORDER_TYPE_TAKE_AWAY = "TAKE_AWAY"

    // Payment Method
    const val PAYMENT_METHOD_CASH = "CASH"
    const val PAYMENT_METHOD_VIETQR = "VIETQR"

    // Table Status
    const val TABLE_STATUS_AVAILABLE = "AVAILABLE"
    const val TABLE_STATUS_OCCUPIED = "OCCUPIED"
    const val TABLE_STATUS_PAYMENT_PENDING = "PAYMENT_PENDING"

    // OrderItem Prep Status
    const val PREP_STATUS_PENDING = "PENDING"
    const val PREP_STATUS_PREPARING = "PREPARING"
    const val PREP_STATUS_DONE = "DONE"
    const val PREP_STATUS_SERVED = "SERVED"
    const val PREP_STATUS_CANCELLED = "CANCELLED"

    // Notification Constants
    const val ROLE_STAFF = "STAFF"
    const val NOTIFICATION_TYPE_ORDER_READY = "ORDER_READY"
}
