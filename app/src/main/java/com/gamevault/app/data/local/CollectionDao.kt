package com.gamevault.app.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface CollectionDao{
 @Query("SELECT * FROM collection_entries ORDER BY gameName") fun observeAll():Flow<List<CollectionEntity>>
 @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun insert(entry:CollectionEntity)
 @Query("DELETE FROM collection_entries WHERE gameId=:id") suspend fun delete(id:Int)
}
