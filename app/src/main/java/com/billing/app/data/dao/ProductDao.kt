package com.billing.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.billing.app.data.entity.ProductEntity
import com.billing.app.data.model.Division
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE division = :division ORDER BY name COLLATE NOCASE ASC, id ASC")
    fun observeByDivision(division: Division): Flow<List<ProductEntity>>

    @Query(
        """
        SELECT * FROM products
        WHERE division = :division AND is_active = 1
        ORDER BY name COLLATE NOCASE ASC, id ASC
        """
    )
    fun observeActiveByDivision(division: Division): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun observeById(id: Long): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getById(id: Long): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(product: ProductEntity): Long

    @Update
    suspend fun update(product: ProductEntity)

    @Query("UPDATE products SET is_active = :isActive WHERE id = :id")
    suspend fun setActive(id: Long, isActive: Boolean)
}

