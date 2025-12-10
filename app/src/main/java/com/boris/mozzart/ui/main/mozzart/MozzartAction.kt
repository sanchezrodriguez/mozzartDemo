package com.boris.mozzart.ui.main.mozzart

sealed interface MozzartAction {
    data object RetryLoad : MozzartAction
    data class SelectSport(val sportId: Int) : MozzartAction
    data class SelectDateCategory(val category: Match.MatchDateCategory) : MozzartAction
}