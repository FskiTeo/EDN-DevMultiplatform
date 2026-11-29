package fr.m2.pokequiz.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun getDatabaseBuilder(context: Context): RoomDatabase.Builder<PokeQuizDatabase> {
    val appContext = context.applicationContext
    val dbFile = appContext.getDatabasePath("pokequiz.db")
    return Room.databaseBuilder<PokeQuizDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
