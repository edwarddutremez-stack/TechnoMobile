package com.gamevault.app

import android.app.Application
import androidx.room.Room
import com.gamevault.app.data.local.GameVaultDatabase

class GameVaultApplication : Application() {
    val database by lazy {
        Room.databaseBuilder(this, GameVaultDatabase::class.java, "gamevault.db").build()
    }
}
