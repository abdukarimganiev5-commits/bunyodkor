package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ArendaDao {

    // Products
    @Query("SELECT * FROM products ORDER BY name COLLATE NOCASE ASC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): ProductEntity?

    @Query("SELECT * FROM products WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)) LIMIT 1")
    suspend fun findProductByName(name: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    // Rentals
    @Query("SELECT * FROM rentals WHERE isReturned = 0 ORDER BY rentDateEpochDay DESC, id DESC")
    fun observeActiveRentals(): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE isReturned = 1 ORDER BY returnDateEpochDay DESC, id DESC")
    fun observeReturnedRentals(): Flow<List<RentalEntity>>

    @Query("SELECT * FROM rentals WHERE id = :id LIMIT 1")
    suspend fun getRentalById(id: Int): RentalEntity?

    @Query("SELECT * FROM rentals WHERE isReturned = 0 AND productId = :productId")
    suspend fun getActiveRentalsForProduct(productId: Int): List<RentalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRental(rental: RentalEntity): Long

    @Update
    suspend fun updateRental(rental: RentalEntity)

    // Debts
    @Query("SELECT * FROM debts ORDER BY dateAddedEpochDay DESC, id DESC")
    fun observeDebts(): Flow<List<DebtEntity>>

    @Query("SELECT * FROM debts WHERE id = :id LIMIT 1")
    suspend fun getDebtById(id: Int): DebtEntity?

    @Query("SELECT * FROM debts WHERE LOWER(TRIM(debtorName)) = LOWER(TRIM(:name)) AND phone = :phone LIMIT 1")
    suspend fun findDebtByNameAndPhone(name: String, phone: String): DebtEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDebt(debt: DebtEntity): Long

    @Update
    suspend fun updateDebt(debt: DebtEntity)

    @Delete
    suspend fun deleteDebt(debt: DebtEntity)
}
