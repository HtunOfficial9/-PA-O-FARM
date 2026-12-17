package com.example.data.repository

import android.content.Context
import com.example.data.local.SeedAgriculturalData
import com.example.data.model.MarketPrice
import com.example.data.remote.FirebaseHelper
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

class MarketRepository(private val context: Context) {

    private val _prices = MutableStateFlow<List<MarketPrice>>(SeedAgriculturalData.marketPrices)
    val prices: Flow<List<MarketPrice>> = _prices.asStateFlow()

    init {
        fetchPrices()
    }

    fun fetchPrices() {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            db.collection("market_prices")
                .addSnapshotListener { snapshot: QuerySnapshot?, error: FirebaseFirestoreException? ->
                    if (error == null && snapshot != null && !snapshot.isEmpty) {
                        val remoteList = snapshot.documents.mapNotNull { doc: DocumentSnapshot ->
                            doc.toObject(MarketPrice::class.java)?.copy(id = doc.id)
                        }
                        if (remoteList.isNotEmpty()) {
                            _prices.value = remoteList
                        }
                    }
                }
        }
    }

    suspend fun submitProposedPrice(
        cropName: String,
        price: Long,
        unit: String,
        marketName: String,
        submittedBy: String,
        submittedByName: String
    ): Result<MarketPrice> {
        val newPrice = MarketPrice(
            id = "price_" + UUID.randomUUID().toString().take(8),
            cropName = cropName,
            price = price,
            unit = unit,
            marketName = marketName,
            submittedBy = submittedBy,
            submittedByName = submittedByName,
            verified = false,
            updatedAt = System.currentTimeMillis(),
            previousPrice = price
        )

        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            try {
                db.collection("market_prices").document(newPrice.id).set(newPrice)
            } catch (e: Exception) {
                // Keep local
            }
        }

        // Add to local state flow so farmer sees it immediately as proposed
        _prices.value = listOf(newPrice) + _prices.value
        return Result.success(newPrice)
    }

    suspend fun verifyPrice(priceId: String): Result<Unit> {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            try {
                db.collection("market_prices").document(priceId).update("verified", true)
            } catch (e: Exception) {
                // continue
            }
        }
        _prices.value = _prices.value.map {
            if (it.id == priceId) it.copy(verified = true) else it
        }
        return Result.success(Unit)
    }
}
