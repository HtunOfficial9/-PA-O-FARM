package com.example

import com.example.data.local.SeedAgriculturalData
import com.example.utils.AppLanguage
import com.example.utils.AppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testSeedCropsValidity() {
        val crops = SeedAgriculturalData.crops
        assertTrue("Seed crops list must not be empty", crops.isNotEmpty())
        crops.forEach { crop ->
            assertTrue("Crop id must not be blank", crop.id.isNotBlank())
            assertTrue("Crop name (Myanmar) must not be blank", crop.nameMy.isNotBlank())
            assertTrue("Crop name (Pa-O) must not be blank", crop.namePao.isNotBlank())
            assertTrue("Growing conditions must not be blank", crop.suitableConditions.isNotBlank())
            assertTrue("Pest and disease instructions must not be blank", crop.pestAndDisease.isNotBlank())
        }
    }

    @Test
    fun testSeedMarketPrices() {
        val prices = SeedAgriculturalData.marketPrices
        assertTrue("Market prices list must not be empty", prices.isNotEmpty())
        val verifiedPrices = prices.filter { it.verified }
        assertTrue("Must include verified market prices from trading hubs", verifiedPrices.isNotEmpty())
    }

    @Test
    fun testLanguageLocalizationToggle() {
        AppStrings.currentLanguage = AppLanguage.BURMESE
        assertEquals("ပအိုဝ်းလုမ်း စိုက်ပျိုးရေး", AppStrings.appName)

        AppStrings.currentLanguage = AppLanguage.PAO
        assertEquals("ပအိုဝ်ႏလုမ်း လုဲင်းလွိုးဆို့ꩪရုဲင်", AppStrings.appName)
    }
}
