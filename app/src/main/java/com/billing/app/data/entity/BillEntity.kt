package com.billing.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.billing.app.data.model.BillStatus
import com.billing.app.data.model.Division

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.RESTRICT
        )
    ],
    indices = [
        Index(value = ["division", "bill_number"], unique = true),
        Index(value = ["customer_id"])
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "division")
    val division: Division,
    @ColumnInfo(name = "bill_number")
    val billNumber: Int,
    @ColumnInfo(name = "customer_id")
    val customerId: Long,
    @ColumnInfo(name = "bill_date")
    val billDate: Long,
    @ColumnInfo(name = "total_paise")
    val totalPaise: Long,
    @ColumnInfo(name = "created_by")
    val createdBy: String,
    @ColumnInfo(name = "status")
    val status: BillStatus = BillStatus.ACTIVE,
    @ColumnInfo(name = "cancelled_at")
    val cancelledAt: Long? = null
) {
    init {
        require(billNumber >= 1) { "Bill number must be at least 1" }
        require(totalPaise >= 0L) { "Total cannot be negative" }
    }
}

