package fr.m2.pokequiz.data.local

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationTest {
    private val schemaV1 = Json.parseToJsonElement(
        File("schemas/fr.m2.pokequiz.data.local.PokeQuizDatabase/1.json").readText(),
    ).jsonObject.getValue("database").jsonObject

    private fun createV1Database(path: String) {
        val connection = BundledSQLiteDriver().open(path)
        schemaV1.getValue("entities").jsonArray.forEach { entity ->
            val table = entity.jsonObject.getValue("tableName").jsonPrimitive.content
            connection.execSQL(entity.jsonObject.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
            entity.jsonObject["indices"]?.jsonArray?.forEach { index ->
                connection.execSQL(index.jsonObject.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", table))
            }
        }
        schemaV1.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
        connection.execSQL(
            "INSERT INTO scores (pseudo, points, totalTimeMs, hintsUsed, playedAtEpochMs) VALUES ('Sacha', 33, 60000, 1, 0)",
        )
        connection.execSQL("PRAGMA user_version = 1")
        connection.close()
    }

    @Test
    fun version1IsMigratedToVersion2KeepingScores() = runBlocking {
        val path = Files.createTempDirectory("migration").resolve("pokequiz.db").toString()
        createV1Database(path)

        val db = buildPokeQuizDatabase(Room.databaseBuilder<PokeQuizDatabase>(name = path))
        val scores = RoomScoreRepository(db.scoreDao()).leaderboard().first()
        db.close()

        assertEquals(listOf("Sacha"), scores.map { it.pseudo })
        assertEquals(0, scores.single().bestStreak)
    }
}
