package com.boris.mozzart.ui.main.mozzart

import androidx.compose.runtime.Immutable
import com.boris.mozzart.data.dto.CompetitionsDtoItem
import com.boris.mozzart.data.dto.MatchesDtoItem
import com.boris.mozzart.data.dto.SportsDtoItem
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters


@Immutable
data class MozzartUiState(
    val loadInProgress: Boolean = false,
    val loadMatchesInProgress: Boolean = false,
    val loadErrorType: Boolean? = null,
    val sports: List<Sport>? = null,
    val liveMatches: List<Match>? = null,
    val upcomingMatches: List<Match>? = null,
    val selectedDateCategory: Match.MatchDateCategory = Match.MatchDateCategory.TODAY, // NOVO: Odabrana kategorija
    val filteredUpcomingMatches: List<Match>? = null
)

@Immutable
data class Sport(
    val id: Int,
    val name: String,
    val selected: Boolean,
    val iconUrl: String? = null
)

@Immutable
data class Competition(
    val id: Int,
    val sportId: Int,
    val name: String,
    val competitionIconUrl: String?
)

@Immutable
data class Match(
    val id: Int,
    val competitionId: Int,
    val status: String,
    val homeTeam: String,
    val awayTeam: String,
    val homeTeamAvatar: String? = null,
    val awayTeamAvatar: String? = null,
    val result: Result? = null,
    val date: String = "",
    val currentTime: String? = null,
    val competitionIconUrl: String? = null,
    val competitionName: String? = null,
    val dateCategory: MatchDateCategory = MatchDateCategory.TODAY
) {
    @Immutable
    data class Result(
        val home: Int,
        val away: Int
    )
    enum class MatchDateCategory {
        TODAY,
        TOMORROW,
        WEEKEND,
        NEXT_WEEK
    }
}

fun MatchesDtoItem.Result.toUi(): Match.Result? {
    return if (home != null && away != null) {
        return Match.Result(home, away)
    } else {
        null
    }
}


fun SportsDtoItem.toUi(index: Int): Sport? {
    return if (id != null && name != null) {
        Sport(id = id, name = name, selected = index == 0, iconUrl = sportIconUrl)
    } else null
}

fun CompetitionsDtoItem.toUi(): Competition? {
    return if (id != null && sportId != null && name != null) {
        Competition(
            id = id,
            sportId = sportId,
            name = name,
            competitionIconUrl = competitionIconUrl
        )
    } else null
}

fun MatchesDtoItem.toUi(): Match? {
    return if (id != null && competitionId != null && homeTeam != null && awayTeam != null && status != null) {
        Match(
            id = id,
            competitionId = competitionId,
            homeTeam = homeTeam,
            awayTeam = awayTeam,
            status = status,
            result = result?.toUi(),
            currentTime = currentTime,
            homeTeamAvatar = homeTeamAvatar,
            awayTeamAvatar = awayTeamAvatar,
            date = extractTime(date),
            dateCategory = calculateMatchDateCategory(date)
        )
    } else null
}

fun calculateMatchDateCategory(dateString: String?): Match.MatchDateCategory {
    if (dateString == null) return Match.MatchDateCategory.NEXT_WEEK

    val dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    val matchDate = try {
        val localDateTime = java.time.LocalDateTime.parse(dateString, dateTimeFormatter)
        localDateTime.toLocalDate()
    } catch (_: Exception) {
        return Match.MatchDateCategory.NEXT_WEEK
    }

    val today = LocalDate.now()
    val tomorrow = today.plusDays(1)

    val nextWeekStart = today.with(TemporalAdjusters.next(DayOfWeek.MONDAY))
    val nextWeekEnd = nextWeekStart.plusDays(6)

    if (matchDate.isBefore(today)) return Match.MatchDateCategory.NEXT_WEEK

    return when {
        matchDate.isEqual(today) -> Match.MatchDateCategory.TODAY
        matchDate.isEqual(tomorrow) -> Match.MatchDateCategory.TOMORROW


        (matchDate.dayOfWeek == DayOfWeek.SATURDAY || matchDate.dayOfWeek == DayOfWeek.SUNDAY) &&
                matchDate.isBefore(nextWeekStart) -> Match.MatchDateCategory.WEEKEND

        (matchDate.isAfter(nextWeekStart.minusDays(1)) || matchDate.isEqual(nextWeekStart)) &&
                (matchDate.isBefore(nextWeekEnd.plusDays(1)) || matchDate.isEqual(nextWeekEnd)) -> Match.MatchDateCategory.NEXT_WEEK

        else -> Match.MatchDateCategory.NEXT_WEEK
    }
}

private fun extractTime(dateString: String?): String {
    if (dateString == null) return ""

    val inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    val outputFormatter = DateTimeFormatter.ofPattern("HH:mm")

    return try {
        val localDateTime = java.time.LocalDateTime.parse(dateString, inputFormatter)
        localDateTime.format(outputFormatter)
    } catch (_: Exception) {
        ""
    }
}