package com.example

import com.example.data.model.FarmRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleRobolectricTest {

    @Test
    fun testFarmRecordCreation() {
        val record = FarmRecord(
            id = "farm_test_1",
            ownerUid = "farmer_123",
            farmName = "ကုန်းသာ စံပြခြံ",
            cropName = "အာလူး",
            plantingDate = "၂၀၂၆-၁၁-၁၀",
            harvestDate = "၂၀၂၇-၀၂-၁၅",
            township = "တောင်ကြီး",
            expenses = 350000L,
            harvestQuantity = "၅၀၀ ပိဿာ"
        )
        assertNotNull(record)
        assertEquals("ကုန်းသာ စံပြခြံ", record.farmName)
        assertEquals(350000L, record.expenses)
        assertEquals("တောင်ကြီး", record.township)
    }
}
