package com.billing.app

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.room.withTransaction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.billing.app.data.AppDatabase
import com.billing.app.data.entity.BillEntity
import com.billing.app.data.entity.BillItemEntity
import com.billing.app.data.entity.CustomerEntity
import com.billing.app.data.entity.ProductEntity
import com.billing.app.data.model.BillStatus
import com.billing.app.data.model.Division
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        database.openHelper.writableDatabase.setForeignKeyConstraintsEnabled(true)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun customer_saveReadAndDivisionIsolation() = runBlocking {
        val sweetsId = database.customerDao().insert(
            CustomerEntity(
                division = Division.SWEETS,
                name = "Ramesh Traders",
                phone = "9876543210",
                createdAt = 1_000L
            )
        )
        // Same phone in bakery is allowed
        val bakeryId = database.customerDao().insert(
            CustomerEntity(
                division = Division.BAKERY,
                name = "Ramesh Bakery",
                phone = "9876543210",
                createdAt = 2_000L
            )
        )

        val sweetsCustomers = database.customerDao().observeByDivision(Division.SWEETS).first()
        val bakeryCustomers = database.customerDao().observeByDivision(Division.BAKERY).first()

        assertEquals(listOf(sweetsId), sweetsCustomers.map { it.id })
        assertEquals(listOf(bakeryId), bakeryCustomers.map { it.id })
        assertEquals("Ramesh Traders", database.customerDao().getById(sweetsId)?.name)
    }

    @Test(expected = SQLiteConstraintException::class)
    fun customer_duplicatePhoneInSameDivisionFails() = runBlocking {
        database.customerDao().insert(
            CustomerEntity(
                division = Division.SWEETS,
                name = "Amit",
                phone = "9999999999",
                createdAt = 1_000L
            )
        )
        database.customerDao().insert(
            CustomerEntity(
                division = Division.SWEETS,
                name = "Amit 2",
                phone = "9999999999",
                createdAt = 2_000L
            )
        )
        Unit
    }

    @Test
    fun product_saveReadAndActiveFilter() = runBlocking {
        val activeId = database.productDao().insert(
            ProductEntity(
                division = Division.BAKERY,
                name = "Plum Cake",
                defaultRatePaise = 45_000L,
                seasonNote = "Christmas",
                isActive = true,
                createdAt = 1_000L
            )
        )
        val hiddenId = database.productDao().insert(
            ProductEntity(
                division = Division.BAKERY,
                name = "Mango Pastry",
                defaultRatePaise = 12_000L,
                isActive = false,
                createdAt = 2_000L
            )
        )

        val all = database.productDao().observeByDivision(Division.BAKERY).first()
        val active = database.productDao().observeActiveByDivision(Division.BAKERY).first()

        assertEquals(setOf(activeId, hiddenId), all.map { it.id }.toSet())
        assertEquals(listOf(activeId), active.map { it.id })
        assertTrue(database.productDao().observeByDivision(Division.SWEETS).first().isEmpty())
    }

    @Test
    fun bill_saveReadCancelAndProductSnapshotIsolation() = runBlocking {
        val customerId = database.customerDao().insert(
            CustomerEntity(
                division = Division.SWEETS,
                name = "Sharma Sweets",
                phone = "9000011111",
                createdAt = 1_000L
            )
        )
        val productId = database.productDao().insert(
            ProductEntity(
                division = Division.SWEETS,
                name = "Kaju Katli",
                defaultRatePaise = 64_000L,
                createdAt = 1_000L
            )
        )

        val billId1 = database.withTransaction {
            val nextNumber = (database.billDao().getMaxBillNumber(Division.SWEETS) ?: 0) + 1
            val insertedBillId = database.billDao().insert(
                BillEntity(
                    division = Division.SWEETS,
                    billNumber = nextNumber,
                    customerId = customerId,
                    billDate = 10_000L,
                    totalPaise = 128_000L,
                    createdBy = "Father"
                )
            )
            database.billItemDao().insertAll(
                listOf(
                    BillItemEntity(
                        billId = insertedBillId,
                        productId = productId,
                        productName = "Kaju Katli",
                        quantity = 2,
                        ratePaise = 64_000L,
                        amountPaise = 128_000L
                    )
                )
            )
            insertedBillId
        }

        // Update product name and rate after bill creation
        database.productDao().update(
            ProductEntity(
                id = productId,
                division = Division.SWEETS,
                name = "Special Kaju Katli",
                defaultRatePaise = 72_000L,
                isActive = true,
                createdAt = 1_000L
            )
        )

        // Cancel bill #1 and verify running total becomes 0 while bill & items remain
        val rowsUpdated = database.billDao().cancelBill(billId1, cancelledAt = 20_000L)
        assertEquals(1, rowsUpdated)

        val billWithItems = database.billDao().getBillWithItems(billId1)
        assertNotNull(billWithItems)
        assertEquals(BillStatus.CANCELLED, billWithItems?.bill?.status)
        assertEquals(20_000L, billWithItems?.bill?.cancelledAt)
        assertEquals("Kaju Katli", billWithItems?.items?.single()?.productName)
        assertEquals(64_000L, billWithItems?.items?.single()?.ratePaise)
        assertEquals(0L, database.billDao().getCustomerRunningTotal(customerId))

        // Next bill number in SWEETS does not reuse cancelled #1
        assertEquals(1, database.billDao().getMaxBillNumber(Division.SWEETS))
        // BAKERY numbering remains separate
        assertNull(database.billDao().getMaxBillNumber(Division.BAKERY))
    }

    @Test(expected = SQLiteConstraintException::class)
    fun bill_duplicateNumberInSameDivisionFails() = runBlocking {
        val customerId = database.customerDao().insert(
            CustomerEntity(
                division = Division.BAKERY,
                name = "Verma Cafe",
                phone = "9888877777",
                createdAt = 1_000L
            )
        )
        database.billDao().insert(
            BillEntity(
                division = Division.BAKERY,
                billNumber = 1,
                customerId = customerId,
                billDate = 10_000L,
                totalPaise = 50_000L,
                createdBy = "Staff"
            )
        )
        database.billDao().insert(
            BillEntity(
                division = Division.BAKERY,
                billNumber = 1,
                customerId = customerId,
                billDate = 11_000L,
                totalPaise = 60_000L,
                createdBy = "Staff"
            )
        )
        Unit
    }
}

