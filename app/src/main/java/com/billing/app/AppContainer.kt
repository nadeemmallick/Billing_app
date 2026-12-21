package com.billing.app

import android.content.Context
import com.billing.app.data.AppDatabase
import com.billing.app.data.dao.BillDao
import com.billing.app.data.dao.BillItemDao
import com.billing.app.data.dao.CustomerDao
import com.billing.app.data.dao.ProductDao

/**
 * Manual dependency container for the app.
 * Hilt is intentionally not used per tech-stack.md.
 */
class AppContainer(
    private val appContext: Context
) {
    val database: AppDatabase by lazy { AppDatabase.create(appContext) }

    val customerDao: CustomerDao get() = database.customerDao()
    val productDao: ProductDao get() = database.productDao()
    val billDao: BillDao get() = database.billDao()
    val billItemDao: BillItemDao get() = database.billItemDao()
}
