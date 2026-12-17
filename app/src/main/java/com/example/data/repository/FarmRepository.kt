package com.example.data.repository

import android.content.Context
import com.example.data.local.room.AppDatabase
import com.example.data.local.room.FarmRecordEntity
import com.example.data.model.FarmRecord
import com.example.data.remote.FirebaseHelper
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID

class FarmRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val dao = db.farmDao()

    fun getRecords(ownerUid: String): Flow<List<FarmRecord>> {
        return dao.getAllRecords().map { entities ->
            val domainList = entities.map { it.toDomain() }
            if (ownerUid.isBlank()) {
                domainList
            } else {
                domainList.filter { it.ownerUid == ownerUid || it.ownerUid.startsWith("offline_") }
            }
        }
    }

    suspend fun saveRecord(record: FarmRecord): Result<FarmRecord> {
        val targetId = if (record.id.isBlank()) "farm_" + UUID.randomUUID().toString().take(8) else record.id
        val finalized = record.copy(
            id = targetId,
            updatedAt = System.currentTimeMillis(),
            createdAt = if (record.createdAt == 0L) System.currentTimeMillis() else record.createdAt
        )

        // Save in Room local SQLite database first (guarantees offline availability)
        dao.insertRecord(FarmRecordEntity.fromDomain(finalized))

        // Sync with Firestore if connected
        val firestore: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (firestore != null && finalized.ownerUid.isNotBlank()) {
            try {
                firestore.collection("farm_records").document(finalized.id).set(finalized)
            } catch (e: Exception) {
                // Keep local
            }
        }

        return Result.success(finalized)
    }

    suspend fun deleteRecord(recordId: String, ownerUid: String): Result<Unit> {
        dao.deleteById(recordId)

        val firestore: FirebaseFirestore? = FirebaseHelper.getFirestore(context)
        if (firestore != null) {
            try {
                firestore.collection("farm_records").document(recordId).delete()
            } catch (e: Exception) {
                // continue
            }
        }
        return Result.success(Unit)
    }
}
