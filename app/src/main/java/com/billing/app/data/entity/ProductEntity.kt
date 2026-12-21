package com.billing.app.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.billing.app.data.model.Division

@Entity(
    tableName = "products",
    indices = [
        Index(value = ["division"])
    ]
)
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "division")
    val division: Division,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "default_rate_paise")
    val defaultRatePaise: Long,
    @ColumnInfo(name = "season_note")
    val seasonNote: String? = null,
    @ColumnInfo(name = "is_active", defaultValue = "1")
    val isActive: Boolean = true,
    @ColumnInfo(name = "created_at")
    val createdAt: Long
) {
    init {
        require(defaultRatePaise >= 0L) { "Default rate cannot be negative" }
    }
}

