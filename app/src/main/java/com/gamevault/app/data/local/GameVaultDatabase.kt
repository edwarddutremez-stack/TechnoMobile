package com.gamevault.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [CollectionEntity::class], version = 1, exportSchema = false)
abstract class GameVaultDatabase : RoomDatabase() {
    abstract fun collectionDao(): CollectionDao
}
