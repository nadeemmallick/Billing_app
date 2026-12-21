package com.billing.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.billing.app.data.entity.CustomerEntity
import com.billing.app.data.model.Division
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers WHERE division = :division ORDER BY name COLLATE NOCASE ASC, id ASC")
    fun observeByDivision(division: Division): Flow<List<CustomerEntity>>

    @Query(
        """
        SELECT * FROM customers
        WHERE division = :division
          AND (name LIKE '%' || :query || '%' OR phone LIKE '%' || :query || '%')
        ORDER BY name COLLATE NOCASE ASC, id ASC
        """
    )
    fun searchByDivision(division: Division, query: String): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun observeById(id: Long): Flow<CustomerEntity?>

    @Query("SELECT * FROM customers WHERE id = :id")
    suspend fun getById(id: Long): CustomerEntity?

    @Query("SELECT * FROM customers WHERE division = :division AND phone = :phone LIMIT 1")
    suspend fun getByPhone(division: Division, phone: String): CustomerEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(customer: CustomerEntity): Long

    @Update
    suspend fun update(customer: CustomerEntity)
}

