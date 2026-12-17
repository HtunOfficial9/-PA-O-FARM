package com.example.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.FarmRecord

@Entity(tableName = "farm_records")
data class FarmRecordEntity(
    @PrimaryKey val id: String,
    val ownerUid: String,
    val farmName: String,
    val cropName: String,
    val plantingDate: String,
    val harvestDate: String,
    val township: String,
    val expenses: Long,
    val harvestQuantity: String,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long
) {
    fun toDomain(): FarmRecord = FarmRecord(
        id = id,
        ownerUid = ownerUid,
        farmName = farmName,
        cropName = cropName,
        plantingDate = plantingDate,
        harvestDate = harvestDate,
        township = township,
        expenses = expenses,
        harvestQuantity = harvestQuantity,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    companion object {
        fun fromDomain(record: FarmRecord): FarmRecordEntity = FarmRecordEntity(
            id = record.id,
            ownerUid = record.ownerUid,
            farmName = record.farmName,
            cropName = record.cropName,
            plantingDate = record.plantingDate,
            harvestDate = record.harvestDate,
            township = record.township,
            expenses = record.expenses,
            harvestQuantity = record.harvestQuantity,
            notes = record.notes,
            createdAt = record.createdAt,
            updatedAt = record.updatedAt
        )
    }
}
