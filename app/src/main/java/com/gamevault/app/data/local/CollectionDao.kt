package com.gamevault.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {

    // Observe all games stored in the collection.
    @Query(
        "SELECT * FROM collection_entries ORDER BY gameName"
    )
    fun observeAll(): Flow<List<CollectionEntity>>

    // Ignore a game if it already exists.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(entry: CollectionEntity): Long

    // Delete a game from the collection.
    @Query(
        "DELETE FROM collection_entries WHERE gameId = :id"
    )
    suspend fun delete(id: Int)

    // Check whether a game already exists.
    @Query(
        "SELECT EXISTS(SELECT 1 FROM collection_entries WHERE gameId = :id)"
    )
    suspend fun exists(id: Int): Boolean
}