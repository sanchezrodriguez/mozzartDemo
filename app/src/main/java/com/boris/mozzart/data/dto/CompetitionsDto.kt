package com.boris.mozzart.data.dto


import kotlinx.serialization.Serializable

@Serializable
data class CompetitionsDtoItem(
    val id: Int?,
    val sportId: Int?,
    val name: String?,
    val competitionIconUrl: String?
)

typealias CompetitionsDto = List<CompetitionsDtoItem>