package com.example.data

import androidx.room.withTransaction
import com.example.domain.ArendaUtils
import com.example.domain.CartItem
import com.example.domain.ReceiptLine
import com.example.domain.ReturnReceipt
import kotlinx.coroutines.flow.Flow

class ArendaRepository(
    private val database: ArendaDatabase,
    private val dao: ArendaDao = database.arendaDao(),
) {
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val activeRentals: Flow<List<RentalEntity>> = dao.observeActiveRentals()
    val returnedRentals: Flow<List<RentalEntity>> = dao.observeReturnedRentals()
    val debts: Flow<List<DebtEntity>> = dao.observeDebts()

    suspend fun addOrRestockProduct(name: String, dailyPrice: Double, quantity: Int): Boolean {
        val cleanName = name.trim()
        return database.withTransaction {
            val existing = dao.findProductByName(cleanName)
            if (existing != null) {
                dao.updateProduct(
                    existing.copy(
                        totalQuantity = existing.totalQuantity + quantity,
                        availableQuantity = existing.availableQuantity + quantity,
                        dailyPrice = dailyPrice,
                    )
                )
                false
            } else {
                dao.insertProduct(
                    ProductEntity(
                        name = cleanName,
                        dailyPrice = dailyPrice,
                        totalQuantity = quantity,
                        availableQuantity = quantity,
                    )
                )
                true
            }
        }
    }

    suspend fun updateProduct(product: ProductEntity) {
        dao.updateProduct(product)
    }

    suspend fun deleteProductIfSafe(product: ProductEntity): Result<Unit> {
        return database.withTransaction {
            val rented = product.totalQuantity - product.availableQuantity
            if (rented > 0) {
                Result.failure(IllegalStateException("PRODUCT_RENTED:$rented"))
            } else {
                dao.deleteProduct(product)
                Result.success(Unit)
            }
        }
    }

    suspend fun rentOutCart(
        clientName: String,
        clientPhone: String,
        rentDateEpochDay: Long,
        items: List<CartItem>,
    ): Result<Int> {
        val cleanName = clientName.trim()
        val cleanPhone = clientPhone.trim()
        return database.withTransaction {
            for (item in items) {
                val product = dao.getProductById(item.productId)
                    ?: return@withTransaction Result.failure(IllegalStateException("PRODUCT_NOT_FOUND:${item.productName}"))
                val requested = items.filter { it.productId == item.productId }.sumOf { it.quantity }
                if (requested > product.availableQuantity) {
                    return@withTransaction Result.failure(
                        IllegalStateException("INSUFFICIENT:${product.availableQuantity}")
                    )
                }
            }
            for (item in items) {
                val product = dao.getProductById(item.productId)!!
                dao.updateProduct(product.copy(availableQuantity = product.availableQuantity - item.quantity))
                dao.insertRental(
                    RentalEntity(
                        clientName = cleanName,
                        clientPhone = cleanPhone,
                        productId = product.id,
                        productName = product.name,
                        quantity = item.quantity,
                        dailyPrice = item.dailyPrice,
                        rentDateEpochDay = rentDateEpochDay,
                        isReturned = false,
                    )
                )
            }
            Result.success(items.size)
        }
    }

    suspend fun returnSingleRental(
        rentalId: Int,
        returnDateEpochDay: Long = ArendaUtils.todayEpochDay(),
    ): Result<RentalEntity> {
        return database.withTransaction {
            val rental = dao.getRentalById(rentalId)
                ?: return@withTransaction Result.failure(IllegalStateException("RENTAL_NOT_FOUND"))
            if (rental.isReturned) {
                return@withTransaction Result.failure(IllegalStateException("ALREADY_RETURNED"))
            }
            val days = ArendaUtils.calculateDaysUsed(rental.rentDateEpochDay, returnDateEpochDay)
            val cost = ArendaUtils.calculateCost(days, rental.dailyPrice, rental.quantity)
            val updated = rental.copy(
                isReturned = true,
                returnDateEpochDay = returnDateEpochDay,
                daysUsed = days,
                totalCost = cost,
            )
            dao.updateRental(updated)
            val product = dao.getProductById(rental.productId)
            if (product != null) {
                dao.updateProduct(
                    product.copy(
                        availableQuantity = (product.availableQuantity + rental.quantity).coerceAtMost(product.totalQuantity)
                    )
                )
            }
            Result.success(updated)
        }
    }

    suspend fun returnAllRentals(
        rentalsToReturn: List<RentalEntity>,
        returnDateEpochDay: Long = ArendaUtils.todayEpochDay(),
    ): Result<ReturnReceipt> {
        if (rentalsToReturn.isEmpty()) {
            return Result.failure(IllegalStateException("EMPTY_SELECTION"))
        }
        return database.withTransaction {
            val receiptLines = mutableListOf<ReceiptLine>()
            var grandTotal = 0.0
            for (item in rentalsToReturn) {
                val rental = dao.getRentalById(item.id) ?: continue
                if (rental.isReturned) continue
                val days = ArendaUtils.calculateDaysUsed(rental.rentDateEpochDay, returnDateEpochDay)
                val cost = ArendaUtils.calculateCost(days, rental.dailyPrice, rental.quantity)
                dao.updateRental(
                    rental.copy(
                        isReturned = true,
                        returnDateEpochDay = returnDateEpochDay,
                        daysUsed = days,
                        totalCost = cost,
                    )
                )
                val product = dao.getProductById(rental.productId)
                if (product != null) {
                    dao.updateProduct(
                        product.copy(
                            availableQuantity = (product.availableQuantity + rental.quantity).coerceAtMost(product.totalQuantity)
                        )
                    )
                }
                grandTotal += cost
                receiptLines.add(
                    ReceiptLine(
                        productName = rental.productName,
                        quantity = rental.quantity,
                        daysUsed = days,
                        dailyPrice = rental.dailyPrice,
                        totalCost = cost,
                    )
                )
            }
            if (receiptLines.isEmpty()) {
                Result.failure(IllegalStateException("ALREADY_RETURNED"))
            } else {
                Result.success(
                    ReturnReceipt(
                        clientName = rentalsToReturn.first().clientName,
                        clientPhone = rentalsToReturn.first().clientPhone,
                        lines = receiptLines,
                        grandTotal = grandTotal,
                    )
                )
            }
        }
    }

    suspend fun addOrMergeDebt(
        name: String,
        phone: String,
        amount: Double,
        note: String,
        dateEpochDay: Long = ArendaUtils.todayEpochDay(),
    ) {
        val cleanName = name.trim()
        val cleanPhone = phone.trim().ifEmpty { "-" }
        val cleanNote = note.trim().ifEmpty { "-" }
        database.withTransaction {
            val existing = dao.findDebtByNameAndPhone(cleanName, cleanPhone)
            if (existing != null) {
                val mergedNote = when {
                    cleanNote == "-" -> existing.note
                    existing.note == "-" -> cleanNote
                    else -> "${existing.note}; $cleanNote"
                }
                dao.updateDebt(
                    existing.copy(
                        amount = existing.amount + amount,
                        note = mergedNote,
                        dateAddedEpochDay = dateEpochDay,
                    )
                )
            } else {
                dao.insertDebt(
                    DebtEntity(
                        debtorName = cleanName,
                        phone = cleanPhone,
                        amount = amount,
                        note = cleanNote,
                        dateAddedEpochDay = dateEpochDay,
                    )
                )
            }
        }
    }

    /** Returns pair: (wasFullyClosed, remainingAmount) */
    suspend fun partialPayDebt(debtId: Int, payAmount: Double): Result<Pair<String, Double?>> {
        return database.withTransaction {
            val debt = dao.getDebtById(debtId)
                ?: return@withTransaction Result.failure(IllegalStateException("DEBT_NOT_FOUND"))
            if (payAmount >= debt.amount) {
                dao.deleteDebt(debt)
                Result.success(debt.debtorName to null)
            } else {
                val remaining = debt.amount - payAmount
                dao.updateDebt(debt.copy(amount = remaining))
                Result.success(debt.debtorName to remaining)
            }
        }
    }

    suspend fun fullPayDebt(debt: DebtEntity) {
        dao.deleteDebt(debt)
    }
}
