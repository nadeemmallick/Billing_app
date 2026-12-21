package com.billing.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.billing.app.data.dao.BillDao
import com.billing.app.data.dao.BillItemDao
import com.billing.app.data.dao.CustomerDao
import com.billing.app.data.dao.ProductDao
import com.billing.app.data.entity.BillEntity
import com.billing.app.data.entity.BillItemEntity
import com.billing.app.data.entity.CustomerEntity
import com.billing.app.data.entity.ProductEntity

@Database(
    entities = [
        CustomerEntity::class,
        ProductEntity::class,
        BillEntity::class,
        BillItemEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun customerDao(): CustomerDao
    abstract fun productDao(): ProductDao
    abstract fun billDao(): BillDao
    abstract fun billItemDao(): BillItemDao

    companion object {
        const val DATABASE_NAME = "billing.db"

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME
            )
                .addCallback(ForeignKeyCallback)
                .build()

        private val ForeignKeyCallback = object : Callback() {
            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                db.setForeignKeyConstraintsEnabled(true)
            }
        }
    }
}

