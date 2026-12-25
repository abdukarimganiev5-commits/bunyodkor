package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val dailyPrice: Double,
    val totalQuantity: Int,
    val availableQuantity: Int,
)

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clientName: String,
    val clientPhone: String,
    val productId: Int,
    val productName: String,
    val quantity: Int,
    val dailyPrice: Double,
    /** Epoch day in UTC/local calendar (matching C# DateTime.Date) */
    val rentDateEpochDay: Long,
    val returnDateEpochDay: Long? = null,
    val daysUsed: Int = 0,
    val totalCost: Double = 0.0,
    val isReturned: Boolean = false,
)

@Entity(tableName = "debts")
data class DebtEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val debtorName: String,
    val phone: String,
    val amount: Double,
    val note: String,
    val dateAddedEpochDay: Long,
)
