package com.billing.app.data

import androidx.room.TypeConverter
import com.billing.app.data.model.BillStatus
import com.billing.app.data.model.Division

class Converters {
    @TypeConverter
    fun fromDivision(division: Division): String = division.value

    @TypeConverter
    fun toDivision(value: String): Division = Division.fromValue(value)

    @TypeConverter
    fun fromBillStatus(status: BillStatus): String = status.value

    @TypeConverter
    fun toBillStatus(value: String): BillStatus = BillStatus.fromValue(value)
}

