package com.billing.app

import com.billing.app.data.Converters
import com.billing.app.data.entity.BillEntity
import com.billing.app.data.entity.BillItemEntity
import com.billing.app.data.entity.ProductEntity
import com.billing.app.data.model.BillStatus
import com.billing.app.data.model.Division
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DataLayerUnitTest {

    private val converters = Converters()

    @Test
    fun divisionConverter_roundTripsLowercaseValues() {
        assertEquals("sweets", converters.fromDivision(Division.SWEETS))
        assertEquals("bakery", converters.fromDivision(Division.BAKERY))
        assertEquals(Division.SWEETS, converters.toDivision("sweets"))
        assertEquals(Division.BAKERY, converters.toDivision("bakery"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun divisionConverter_rejectsUnknownValue() {
        converters.toDivision("drinks")
    }

    @Test
    fun billStatusConverter_roundTripsLowercaseValues() {
        assertEquals("active", converters.fromBillStatus(BillStatus.ACTIVE))
        assertEquals("cancelled", converters.fromBillStatus(BillStatus.CANCELLED))
        assertEquals(BillStatus.ACTIVE, converters.toBillStatus("active"))
        assertEquals(BillStatus.CANCELLED, converters.toBillStatus("cancelled"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun billStatusConverter_rejectsUnknownValue() {
        converters.toBillStatus("deleted")
    }

    @Test
    fun productEntity_allowsZeroRateAndDefaultsActive() {
        val product = ProductEntity(
            division = Division.BAKERY,
            name = "Sample Box",
            defaultRatePaise = 0L,
            createdAt = 1_000L
        )
        assertEquals(true, product.isActive)
        assertNull(product.seasonNote)
    }

    @Test(expected = IllegalArgumentException::class)
    fun productEntity_rejectsNegativeRate() {
        ProductEntity(
            division = Division.SWEETS,
            name = "Kaju Katli",
            defaultRatePaise = -100L,
            createdAt = 1_000L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun billEntity_rejectsZeroBillNumber() {
        BillEntity(
            division = Division.SWEETS,
            billNumber = 0,
            customerId = 1L,
            billDate = 1_000L,
            totalPaise = 0L,
            createdBy = "Owner"
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun billEntity_rejectsNegativeTotal() {
        BillEntity(
            division = Division.SWEETS,
            billNumber = 1,
            customerId = 1L,
            billDate = 1_000L,
            totalPaise = -1L,
            createdBy = "Owner"
        )
    }

    @Test
    fun billItemEntity_acceptsExactQuantityTimesRate() {
        val item = BillItemEntity(
            billId = 1L,
            productId = 10L,
            productName = "Laddu",
            quantity = 3,
            ratePaise = 45_000L,
            amountPaise = 135_000L
        )
        assertEquals(135_000L, item.amountPaise)
    }

    @Test(expected = IllegalArgumentException::class)
    fun billItemEntity_rejectsZeroQuantity() {
        BillItemEntity(
            billId = 1L,
            productId = 10L,
            productName = "Laddu",
            quantity = 0,
            ratePaise = 45_000L,
            amountPaise = 0L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun billItemEntity_rejectsNegativeRate() {
        BillItemEntity(
            billId = 1L,
            productId = 10L,
            productName = "Laddu",
            quantity = 1,
            ratePaise = -50L,
            amountPaise = -50L
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun billItemEntity_rejectsMismatchedAmount() {
        BillItemEntity(
            billId = 1L,
            productId = 10L,
            productName = "Laddu",
            quantity = 2,
            ratePaise = 45_000L,
            amountPaise = 80_000L
        )
    }
}

