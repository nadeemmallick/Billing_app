package com.billing.app.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.billing.app.data.entity.BillEntity
import com.billing.app.data.model.BillWithItems
import com.billing.app.data.model.Division
import kotlinx.coroutines.flow.Flow

/**
 * Data access for bills.
 * Delete operations are intentionally omitted: bills are cancel-only.
 */
@Dao
interface BillDao {
    @Query("SELECT * FROM bills WHERE division = :division ORDER BY bill_number DESC")
    fun observeByDivision(division: Division): Flow<List<BillEntity>>

    @Query("SELECT * FROM bills WHERE customer_id = :customerId ORDER BY bill_date DESC, bill_number DESC")
    fun observeByCustomer(customerId: Long): Flow<List<BillEntity>>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :billId")
    fun observeBillWithItems(billId: Long): Flow<BillWithItems?>

    @Transaction
    @Query("SELECT * FROM bills WHERE id = :billId")
    suspend fun getBillWithItems(billId: Long): BillWithItems?

    @Query("SELECT MAX(bill_number) FROM bills WHERE division = :division")
    fun observeLatestBillNumber(division: Division): Flow<Int?>

    @Query("SELECT MAX(bill_number) FROM bills WHERE division = :division")
    suspend fun getMaxBillNumber(division: Division): Int?

    @Query(
        """
        SELECT COALESCE(SUM(total_paise), 0)
        FROM bills
        WHERE customer_id = :customerId AND status = 'active'
        """
    )
    fun observeCustomerRunningTotal(customerId: Long): Flow<Long>

    @Query(
        """
        SELECT COALESCE(SUM(total_paise), 0)
        FROM bills
        WHERE customer_id = :customerId AND status = 'active'
        """
    )
    suspend fun getCustomerRunningTotal(customerId: Long): Long

    @Query(
        """
        SELECT COALESCE(SUM(total_paise), 0)
        FROM bills
        WHERE division = :division
          AND status = 'active'
          AND bill_date >= :startEpochMs
          AND bill_date < :endEpochMs
        """
    )
    fun observeTotalForRange(
        division: Division,
        startEpochMs: Long,
        endEpochMs: Long
    ): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(bill: BillEntity): Long

    @Query(
        """
        UPDATE bills
        SET status = 'cancelled', cancelled_at = :cancelledAt
        WHERE id = :billId AND status = 'active'
        """
    )
    suspend fun cancelBill(billId: Long, cancelledAt: Long): Int
}

