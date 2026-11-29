package fr.m2.pokequiz.data.local

import androidx.room.Room
import androidx.room.RoomDatabase
import java.io.File

fun appDataDir(): File =
    File(System.getProperty("user.home"), ".pokequiz").apply { mkdirs() }

fun getDatabaseBuilder(): RoomDatabase.Builder<PokeQuizDatabase> {
    val dbFile = File(appDataDir(), "pokequiz.db")
    return Room.databaseBuilder<PokeQuizDatabase>(name = dbFile.absolutePath)
}
