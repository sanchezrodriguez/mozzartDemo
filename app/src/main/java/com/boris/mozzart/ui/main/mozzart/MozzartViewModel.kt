package com.boris.mozzart.ui.main.mozzart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.boris.mozzart.data.repo.MozzartRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch


class MozzartViewModel(
    private val repository: MozzartRepository
) : ViewModel() {

    private val uiMutableState = MutableStateFlow(MozzartUiState())
    val uiState = uiMutableState.asStateFlow()

    private var allCompetitionsCache: List<Competition> = emptyList()
    private var allMatchesCache: List<Match> = emptyList()
    private var allSportsCache: List<Sport> = emptyList()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            uiMutableState.value = uiMutableState.value.copy(
                loadInProgress = true,
                loadMatchesInProgress = true,
                loadErrorType = null
            )

            val sportsDto = try {
                repository.getSports().firstOrNull()
            } catch (e: Exception) {
                null
            }

            if (sportsDto == null || sportsDto.isEmpty()) {
                uiMutableState.value = uiMutableState.value.copy(
                    loadInProgress = false,
                    loadMatchesInProgress = false,
                    loadErrorType = true
                )
                return@launch
            }

            val sports = sportsDto.mapIndexedNotNull { index, item -> item.toUi(index) }
            allSportsCache = sports

            val currentSelectedId = allSportsCache.firstOrNull()?.id
            val updatedSports = allSportsCache.map { sport ->
                sport.copy(selected = sport.id == currentSelectedId)
            }

            uiMutableState.value = uiMutableState.value.copy(
                sports = updatedSports,
                loadInProgress = false,
                loadErrorType = false
            )

            loadMatchesAndCompetitions(currentSelectedId)
        }
    }

    private suspend fun loadMatchesAndCompetitions(sportId: Int?) {
        uiMutableState.value = uiMutableState.value.copy(loadMatchesInProgress = true)

        coroutineScope {
            val competitionsDeferred = async { repository.getCompetitions().firstOrNull() }
            val matchesDeferred = async { repository.getMatches().firstOrNull() }

            val competitionsDto = competitionsDeferred.await()
            val matchesDto = matchesDeferred.await()

            val competitions = competitionsDto?.mapNotNull { it.toUi() } ?: emptyList()
            if (competitions.isNotEmpty()) {
                allCompetitionsCache = competitions
            }

            val matches = matchesDto?.mapNotNull { it.toUi() } ?: emptyList()
            if (matches.isNotEmpty()) {
                allMatchesCache = matches
            }

            // Pomoćna lista mečeva za trenutno izabrani sport
            val (liveMatches, upcomingMatches) = filterAndSplitMatches(
                sportId = sportId,
                allCompetitions = allCompetitionsCache,
                allMatches = allMatchesCache
            )

            // Inicijalno filtriranje:
            val initialCategory = uiMutableState.value.selectedDateCategory // Očekuje se TODAY
            val initialFilteredMatches = filterUpcomingByDate(upcomingMatches, initialCategory)

            uiMutableState.value = uiMutableState.value.copy(
                liveMatches = liveMatches,
                upcomingMatches = upcomingMatches, // Sada je ovo kompletna lista (za keširanje)
                filteredUpcomingMatches = initialFilteredMatches, // NOVO: Lista spremna za prikaz
                loadMatchesInProgress = false
            )
        }

    }

    private fun filterUpcomingByDate(
        upcomingMatches: List<Match>,
        category: Match.MatchDateCategory
    ): List<Match> {
        return upcomingMatches.filter { it.dateCategory == category }
    }

    private fun selectDateCategory(category: Match.MatchDateCategory) {
        viewModelScope.launch {
            val currentState = uiMutableState.value

            val newFilteredMatches = filterUpcomingByDate(
                currentState.upcomingMatches.orEmpty(),
                category
            )

            uiMutableState.value = currentState.copy(
                selectedDateCategory = category,
                filteredUpcomingMatches = newFilteredMatches
            )
        }
    }

    private fun filterAndSplitMatches(
        sportId: Int?,
        allCompetitions: List<Competition>,
        allMatches: List<Match>
    ): Pair<List<Match>, List<Match>> {

        if (sportId == null) return Pair(emptyList(), emptyList())

        val competitionMap = allCompetitions
            .filter { it.sportId == sportId }
            .associateBy { it.id }

        val filteredMatches = allMatches.filter { match ->
            match.competitionId in competitionMap.keys
        }

        val enrichedMatches = filteredMatches.map { match ->
            val competition = competitionMap[match.competitionId]

            match.copy(
                competitionIconUrl = competition?.competitionIconUrl,
                competitionName = competition?.name
            )
        }

        val live = enrichedMatches.filter { it.status == "LIVE" }
        val upcoming = enrichedMatches.filter { it.status == "PRE_MATCH" }

        return Pair(live, upcoming)
    }

    fun onAction(action: MozzartAction) {
        when (action) {
            MozzartAction.RetryLoad -> loadData()
            is MozzartAction.SelectSport -> selectSport(action.sportId)
            is MozzartAction.SelectDateCategory -> selectDateCategory(action.category)
        }
    }

    private fun selectSport(sportId: Int) {
        val currentState = uiMutableState.value

        val updatedSports = currentState.sports?.map { sport ->
            sport.copy(selected = sport.id == sportId)
        } ?: return

        if (updatedSports.firstOrNull { it.selected }?.id == currentState.sports.firstOrNull { it.selected }?.id) {
            return
        }

        val (newLiveMatches, newUpcomingMatches) = filterAndSplitMatches(
            sportId = sportId,
            allCompetitions = allCompetitionsCache,
            allMatches = allMatchesCache
        )


        val currentCategory = uiMutableState.value.selectedDateCategory
        val newFilteredMatches = filterUpcomingByDate(newUpcomingMatches, currentCategory)

        uiMutableState.value = currentState.copy(
            sports = updatedSports,
            liveMatches = newLiveMatches,
            upcomingMatches = newUpcomingMatches,
            filteredUpcomingMatches = newFilteredMatches
        )
    }

}