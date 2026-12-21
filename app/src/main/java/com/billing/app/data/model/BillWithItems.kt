package com.billing.app.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.billing.app.data.entity.BillEntity
import com.billing.app.data.entity.BillItemEntity

data class BillWithItems(
    @Embedded
    val bill: BillEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "bill_id"
    )
    val items: List<BillItemEntity>
)

