package com.billing.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bill_items",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["id"],
            childColumns = ["bill_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["product_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index(value = ["bill_id"]),
        Index(value = ["product_id"])
    ]
)
data class BillItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "bill_id")
    val billId: Long,
    @ColumnInfo(name = "product_id")
    val productId: Long?,
    @ColumnInfo(name = "product_name")
    val productName: String,
    @ColumnInfo(name = "quantity")
    val quantity: Int,
    @ColumnInfo(name = "rate_paise")
    val ratePaise: Long,
    @ColumnInfo(name = "amount_paise")
    val amountPaise: Long
) {
    init {
        require(quantity >= 1) { "Quantity must be at least 1" }
        require(ratePaise >= 0L) { "Rate cannot be negative" }
        require(amountPaise == quantity.toLong() * ratePaise) {
            "Amount ($amountPaise) must equal quantity ($quantity) * rate ($ratePaise)"
        }
    }
}

