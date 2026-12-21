package com.billing.app.data.model

enum class Division(val value: String) {
    SWEETS("sweets"),
    BAKERY("bakery");

    companion object {
        fun fromValue(value: String): Division =
            entries.firstOrNull { it.value == value }
                ?: throw IllegalArgumentException("Unknown division: $value")
    }
}

enum class BillStatus(val value: String) {
    ACTIVE("active"),
    CANCELLED("cancelled");

    companion object {
        fun fromValue(value: String): BillStatus =
            entries.firstOrNull { it.value == value }
                ?: throw IllegalArgumentException("Unknown bill status: $value")
    }
}

