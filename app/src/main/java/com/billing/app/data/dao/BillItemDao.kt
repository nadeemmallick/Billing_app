package com.billing.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.billing.app.data.entity.BillItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data access for bill line items.
 * Items are immutable snapshots copied at bill creation time.
 */
@Dao
interface BillItemDao {
    @Query("SELECT * FROM bill_items WHERE bill_id = :billId ORDER BY id ASC")
    fun observeByBillId(billId: Long): Flow<List<BillItemEntity>>

    @Query("SELECT * FROM bill_items WHERE bill_id = :billId ORDER BY id ASC")
    suspend fun getByBillId(billId: Long): List<BillItemEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(items: List<BillItemEntity>): List<Long>
}

