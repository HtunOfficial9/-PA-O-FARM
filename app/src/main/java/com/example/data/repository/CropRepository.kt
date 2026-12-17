package com.example.data.repository

import android.content.Context
import com.example.data.local.SeedAgriculturalData
import com.example.data.model.CropGuide
import com.example.data.remote.FirebaseHelper
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QuerySnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CropRepository(private val context: Context) {

    private val _crops = MutableStateFlow<List<CropGuide>>(SeedAgriculturalData.crops)
    val crops: Flow<List<CropGuide>> = _crops.asStateFlow()

    init {
        refreshCrops()
    }

    fun refreshCrops() {
        val db: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (db != null) {
            db.collection("crops")
                .whereEqualTo("published", true)
                .get()
                .addOnSuccessListener { snapshot: QuerySnapshot? ->
                    if (snapshot != null && !snapshot.isEmpty) {
                        val remoteList = snapshot.documents.mapNotNull { it.toObject(CropGuide::class.java) }
                        if (remoteList.isNotEmpty()) {
                            _crops.value = remoteList
                        }
                    }
                }
                .addOnFailureListener {
                    // Retain pre-seeded verified crop data
                }
        }
    }

    fun getCropById(cropId: String): CropGuide? {
        return _crops.value.find { it.id == cropId }
    }

    fun searchAndFilter(query: String, category: String?): List<CropGuide> {
        return _crops.value.filter { crop ->
            val matchesCategory = category.isNullOrBlank() || category == "အားလုံး" || category == "လို့စင်" || crop.category == category
            val matchesQuery = query.isBlank() ||
                    crop.nameMy.contains(query, ignoreCase = true) ||
                    crop.namePao.contains(query, ignoreCase = true) ||
                    crop.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }
}
