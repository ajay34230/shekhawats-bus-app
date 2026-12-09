package com.shekhawat.busfleet.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface LocalEntryDao {
    @Query("SELECT * FROM entries ORDER BY createdAtMillis DESC")
    fun observeAll(): Flow<List<LocalEntryEntity>>

    @Query("SELECT * FROM entries")
    suspend fun getAllOnce(): List<LocalEntryEntity>

    @Query("SELECT * FROM entries WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): LocalEntryEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM entries WHERE reversalOf = :id)")
    suspend fun hasReversal(id: String): Boolean

    @Upsert
    suspend fun upsert(entry: LocalEntryEntity)

    @Upsert
    suspend fun upsertAll(entries: List<LocalEntryEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(entry: LocalEntryEntity)

    @Query("DELETE FROM entries WHERE id = :id")
    suspend fun deleteById(id: String)
}
