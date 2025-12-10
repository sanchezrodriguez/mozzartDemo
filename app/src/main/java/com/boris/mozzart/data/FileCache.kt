package com.boris.mozzart.data


import android.content.Context
import com.boris.mozzart.data.dto.CompetitionsDto
import com.boris.mozzart.data.dto.MatchesDto
import com.boris.mozzart.data.dto.SportsDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileNotFoundException

private const val SPORTS_CACHE_FILE = "sports_cache.json"
private const val COMPETITIONS_CACHE_FILE = "competitions_cache.json"
private const val MATCHES_CACHE_FILE = "matches_cache.json"

class FileCache(private val context: Context, private val json: Json) {


    suspend fun saveSports(dto: SportsDto) = saveToFile(dto, SPORTS_CACHE_FILE)
    suspend fun loadSports(): SportsDto? = loadFromFile(SPORTS_CACHE_FILE)

    suspend fun saveCompetitions(dto: CompetitionsDto) = saveToFile(dto, COMPETITIONS_CACHE_FILE)
    suspend fun loadCompetitions(): CompetitionsDto? = loadFromFile(COMPETITIONS_CACHE_FILE)

    suspend fun saveMatches(dto: MatchesDto) = saveToFile(dto, MATCHES_CACHE_FILE)
    suspend fun loadMatches(): MatchesDto? = loadFromFile(MATCHES_CACHE_FILE)



    private fun getFile(fileName: String): File {
        return File(context.cacheDir, fileName)
    }

    private suspend inline fun <reified T> saveToFile(data: T, fileName: String) = withContext(Dispatchers.IO) {
        try {
            val jsonString = json.encodeToString(data)
            getFile(fileName).writeText(jsonString)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend inline fun <reified T> loadFromFile(fileName: String): T? = withContext(Dispatchers.IO) {
        try {
            val file = getFile(fileName)
            if (!file.exists()) return@withContext null

            val jsonString = file.readText()
            return@withContext json.decodeFromString<T>(jsonString)
        } catch (_: FileNotFoundException) {
            return@withContext null
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }
}