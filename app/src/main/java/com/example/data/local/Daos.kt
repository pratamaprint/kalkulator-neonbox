package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductPriceDao {
    @Query("SELECT * FROM product_prices ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<ProductPriceEntity>>

    @Query("SELECT COUNT(*) FROM product_prices")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ProductPriceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ProductPriceEntity)

    @Query("DELETE FROM product_prices WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MaterialPriceDao {
    @Query("SELECT * FROM material_prices ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<MaterialPriceEntity>>

    @Query("SELECT COUNT(*) FROM material_prices")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MaterialPriceEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MaterialPriceEntity)

    @Query("DELETE FROM material_prices WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface WorkshopSettingsDao {
    @Query("SELECT * FROM workshop_settings WHERE id = 1 LIMIT 1")
    fun observe(): Flow<WorkshopSettingsEntity?>

    @Query("SELECT * FROM workshop_settings WHERE id = 1 LIMIT 1")
    suspend fun getOnce(): WorkshopSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(settings: WorkshopSettingsEntity)
}

@Dao
interface QuotationDao {
    @Query("SELECT * FROM quotations ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<QuotationEntity>>

    @Query("SELECT COUNT(*) FROM quotations")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quotation: QuotationEntity): Long

    @Query("UPDATE quotations SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    @Query("DELETE FROM quotations WHERE id = :id")
    suspend fun deleteById(id: Long)
}
