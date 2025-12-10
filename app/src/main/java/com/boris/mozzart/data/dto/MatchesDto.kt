package com.boris.mozzart.data.dto


import kotlinx.serialization.Serializable
@Serializable
data class MatchesDtoItem(
    val id: Int?,
    val homeTeam: String?,
    val awayTeam: String?,
    val homeTeamAvatar: String?,
    val awayTeamAvatar: String?,
    val date: String?,
    val status: String?,
    val currentTime: String?,
    val result: Result?,
    val sportId: Int?,
    val competitionId: Int?
) {
    @Serializable
    data class Result(
        val home: Int?,
        val away: Int?
    )
}

typealias MatchesDto = List<MatchesDtoItem>