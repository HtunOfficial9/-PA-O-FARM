package com.example.data.local.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    @Query("SELECT * FROM farm_records ORDER BY createdAt DESC")
    fun getAllRecords(): Flow<List<FarmRecordEntity>>

    @Query("SELECT * FROM farm_records WHERE ownerUid = :ownerUid ORDER BY createdAt DESC")
    fun getRecordsByOwner(ownerUid: String): Flow<List<FarmRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: FarmRecordEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<FarmRecordEntity>)

    @Update
    suspend fun updateRecord(record: FarmRecordEntity)

    @Delete
    suspend fun deleteRecord(record: FarmRecordEntity)

    @Query("DELETE FROM farm_records WHERE id = :recordId")
    suspend fun deleteById(recordId: String)
}
