package com.boris.mozzart.data.dto


import kotlinx.serialization.Serializable


@Serializable
data class SportsDtoItem(
    val id: Int?,
    val name: String?,
    val sportIconUrl: String?
)

typealias SportsDto = List<SportsDtoItem>