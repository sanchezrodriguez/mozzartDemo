package com.boris.mozzart.data.repo

import com.boris.mozzart.data.FileCache
import com.boris.mozzart.data.dto.CompetitionsDto
import com.boris.mozzart.data.dto.MatchesDto
import com.boris.mozzart.data.dto.SportsDto
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MozzartRepository(
    private val httpClient: HttpClient,
    private val fileCache: FileCache
) {

    fun getSports(): Flow<SportsDto?> = flow {
        val cachedData = fileCache.loadSports()
        if (cachedData != null) {
            emit(cachedData)
        }
        try {
            val networkData = getSportsFromApi()

            if (networkData != cachedData) {
                fileCache.saveSports(networkData)
                emit(networkData)
            }
        } catch (e: Exception) {
            if (cachedData == null) {
                e.printStackTrace()
                emit(null)
            }
        }
    }

    private suspend fun getSportsFromApi() = httpClient
        .get("sports").body<SportsDto>()

    fun getCompetitions(): Flow<CompetitionsDto?> = flow {
        val cachedData = fileCache.loadCompetitions()
        if (cachedData != null) {
            emit(cachedData)
        }

        try {
            val networkData = getCompetitionsFromApi()
            if (networkData != cachedData) {
                fileCache.saveCompetitions(networkData)
                emit(networkData)
            }
        } catch (e: Exception) {
            if (cachedData == null) {
                e.printStackTrace()
                emit(null)
            }
        }
    }

    private suspend fun getCompetitionsFromApi() = httpClient
        .get("competitions").body<CompetitionsDto>()

    fun getMatches(): Flow<MatchesDto?> = flow {
        val cachedData = fileCache.loadMatches()
        if (cachedData != null) {
            emit(cachedData)
        }

        try {
            val networkData = getMatchesFromApi()
            if (networkData != cachedData) {
                fileCache.saveMatches(networkData)
                emit(networkData)
            }
        } catch (e: Exception) {
            if (cachedData == null) {
                e.printStackTrace()
                emit(null)
            }
        }
    }

    private suspend fun getMatchesFromApi() = httpClient
        .get("matches").body<MatchesDto>()
}