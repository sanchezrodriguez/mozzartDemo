package com.boris.mozzart.ui.main.mozzart

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import coil3.request.ImageRequest
import coil3.request.error
import coil3.svg.SvgDecoder
import com.boris.mozzart.R
import com.boris.mozzart.ui.theme.MozzartTheme

@Composable
fun MozzartScreen(
    uiState: MozzartUiState,
    onAction: (MozzartAction) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { paddingValues ->
        Crossfade(
            targetState = uiState.loadInProgress,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            label = "crossfade"
        ) { loading ->
            when {
                loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                uiState.loadErrorType == true -> {
                    ErrorState(onAction)
                }

                else -> Content(uiState, onAction)
            }
        }
    }
}

@Composable
private fun ErrorState(onAction: (MozzartAction) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.global_loading_error), color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(16.dp))
        Button(onClick = { onAction(MozzartAction.RetryLoad) }) {
            Text(stringResource(R.string.global_try_again))
        }
    }
}

@Composable
private fun Content(uiState: MozzartUiState, onAction: (MozzartAction) -> Unit) {
    val sports = uiState.sports.orEmpty()

    if (sports.isEmpty() && !uiState.loadInProgress) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.empty_sport_events))
        }
    } else {
        Column(modifier = Modifier.fillMaxSize()) {
            SportsHorizontalFilter(
                sports = sports,
                onSportSelected = { onAction(MozzartAction.SelectSport(it)) },
                modifier = Modifier.padding(vertical = 24.dp)
            )

            MainSportContent(
                liveMatches = uiState.liveMatches.orEmpty(),
                hasUpcomingMatches = uiState.upcomingMatches?.isNotEmpty() == true,
                isLoading = uiState.loadMatchesInProgress,
                filteredUpcomingMatches = uiState.filteredUpcomingMatches.orEmpty(),
                selectedCategory = uiState.selectedDateCategory,
                onCategorySelected = { onAction(MozzartAction.SelectDateCategory(it)) }
            )
        }
    }
}


@Composable
fun SportsHorizontalFilter(
    modifier: Modifier = Modifier,
    sports: List<Sport>,
    onSportSelected: (Int) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        items(sports, key = { it.id }) { sport ->
            SportChip(
                sport = sport,
                onClick = { onSportSelected(sport.id) }
            )
        }
    }
}

@Composable
fun SportChip(
    sport: Sport,
    onClick: () -> Unit
) {
    val chipColor = if (sport.selected) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (sport.selected) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(chipColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {

        MozzartIcon(sport.iconUrl)

        if (sport.selected) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = sport.name,
                color = contentColor,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}


@Composable
fun MainSportContent(
    liveMatches: List<Match>,
    hasUpcomingMatches: Boolean,
    filteredUpcomingMatches: List<Match>,
    isLoading: Boolean,
    selectedCategory: Match.MatchDateCategory,
    onCategorySelected: (Match.MatchDateCategory) -> Unit
) {
    val hasContent = liveMatches.isNotEmpty() || hasUpcomingMatches

    if (!hasContent) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (isLoading) {
                CircularProgressIndicator()
            } else {
                Text(stringResource(R.string.empty_matches))
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {

        if (liveMatches.isNotEmpty()) {
            item {
                LabelSection(stringResource(R.string.matches_label_live))
            }
            items(liveMatches) {
                LiveMatchCard(it)
            }
        }

        if (hasUpcomingMatches) {
            item {
                LabelSection(stringResource(R.string.matches_label_prematch))
            }
            item {
                DateCategorySelector(
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected
                )
            }
            items(filteredUpcomingMatches, key = { it.id }) { match ->
                PrematchItem(match = match)
            }
        }

    }
}

@Composable
fun DateCategorySelector(
    selectedCategory: Match.MatchDateCategory,
    onCategorySelected: (Match.MatchDateCategory) -> Unit
) {
    val categories = listOf(
        Match.MatchDateCategory.TODAY to stringResource(R.string.today),
        Match.MatchDateCategory.TOMORROW to stringResource(R.string.tomorrow),
        Match.MatchDateCategory.WEEKEND to stringResource(R.string.weekend),
        Match.MatchDateCategory.NEXT_WEEK to stringResource(R.string.next_week),
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(categories) { (category, label) ->
            val isSelected = category == selectedCategory

            val chipColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }

            val contentColor = if (isSelected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }


            Row(
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(chipColor)
                    .clickable(onClick = {
                        onCategorySelected(category) // Pozivanje callback-a
                    })

                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun LabelSection(label: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(2.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
        )
        Spacer(Modifier.width(8.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
    }
}


@Composable
private fun LiveMatchCard(match: Match) {
    val competitionIconUrl = match.competitionIconUrl
    val currentTimeDisplay = match.currentTime ?: "0'"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp)
            .background(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(8.dp)
            )
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.7f),
                shape = RoundedCornerShape(8.dp)
            )
            .clip(RoundedCornerShape(8.dp))
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (competitionIconUrl != null) {
                        MozzartIcon(match.competitionIconUrl)
                        Spacer(Modifier.width(4.dp))
                    }

                    if (match.competitionName != null) {
                        Text(
                            modifier = Modifier.padding(end = 24.dp),
                            text = match.competitionName,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = Color.Gray
                        )
                    }

                    Text(
                        text = currentTimeDisplay,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Cyan,
                        fontWeight = FontWeight.Bold
                    )
                }

            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MozzartIcon(match.homeTeamAvatar)
            Text(
                match.homeTeam,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            if (match.result != null) {
                Text(
                    match.result.home.toString(),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            MozzartIcon(match.awayTeamAvatar)

            Text(
                match.awayTeam,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            )
            if (match.result != null) {
                Text(
                    match.result.away.toString(),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
fun PrematchItem(match: Match) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {  }
            .border(
                width = 2.dp,
                color = Color.Gray.copy(alpha = 0.2f),
                shape = CutCornerShape(4.dp)
            )
            .clip(CutCornerShape(4.dp))
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            MozzartIcon(match.homeTeamAvatar, showLargeIcon = true)
            Spacer(Modifier.height(4.dp))
            Text(
                match.homeTeam,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier.width(80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (match.competitionIconUrl != null) {
                MozzartIcon(match.competitionIconUrl)
            }
            Spacer(Modifier.height(4.dp))

            if (match.competitionName != null) {
                Text(
                    text = match.competitionName,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    color = Color.Gray
                )
            }
            Spacer(Modifier.height(4.dp))

            val text = when (match.dateCategory) {
                Match.MatchDateCategory.TODAY -> R.string.today
                Match.MatchDateCategory.TOMORROW -> R.string.tomorrow
                Match.MatchDateCategory.WEEKEND -> R.string.weekend
                Match.MatchDateCategory.NEXT_WEEK -> R.string.next_week
            }
            Text(
                text = stringResource(text),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.labelMedium
            )
            if (match.dateCategory == Match.MatchDateCategory.TODAY) {
                Text(
                    text = match.date,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            MozzartIcon(match.awayTeamAvatar, showLargeIcon = true)
            Spacer(Modifier.height(4.dp))
            Text(
                match.awayTeam,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MozzartIcon(url: String?, showLargeIcon: Boolean = false) {
    val painter = rememberAsyncImagePainter(
        model = ImageRequest.Builder(context = LocalContext.current)
            .data(url)
            .decoderFactory(SvgDecoder.Factory())
            .error(R.drawable.ic_launcher_background)
            .build()
    )

    Image(
        painter = painter,
        modifier = Modifier.size(if (showLargeIcon) 40.dp else 20.dp),
        contentDescription = null
    )
}


private fun createMockMozzartUiState(): MozzartUiState {

    val sportFudbal = Sport(
        id = 1,
        name = "Fudbal",
        selected = true
    )
    val sportKosarka = Sport(
        id = 2,
        name = "Košarka",
        selected = false
    )
    val allSports = listOf(sportFudbal, sportKosarka)

    val liveMatches = listOf(
        Match(
            id = 1,
            competitionId = 101,
            status = "LIVE",
            homeTeam = "Crvena Zvezda",
            awayTeam = "Partizan",
            result = Match.Result(home = 1, away = 0)
        ),
        Match(
            id = 2,
            competitionId = 102,
            status = "LIVE",
            homeTeam = "Real Madrid",
            awayTeam = "Barcelona",
            result = Match.Result(home = 2, away = 2)
        )
    )

    val upcomingMatches = listOf(
        Match(
            id = 3,
            competitionId = 101,
            status = "PRE_MATCH",
            homeTeam = "TSC Bačka Topola",
            awayTeam = "Vojvodina"
        ),
        Match(
            id = 4,
            competitionId = 102,
            status = "PRE_MATCH",
            homeTeam = "Atletico Madrid",
            awayTeam = "Valencia"
        ),
        Match(
            id = 5,
            competitionId = 102,
            status = "PRE_MATCH",
            homeTeam = "Sevilla",
            awayTeam = "Betis"
        ),
        Match(
            id = 6,
            competitionId = 101,
            status = "PRE_MATCH",
            homeTeam = "Radnički",
            awayTeam = "Mladost"
        ),
    )

    return MozzartUiState(
        sports = allSports,
        liveMatches = liveMatches,
        filteredUpcomingMatches = upcomingMatches,
        upcomingMatches = upcomingMatches
    )
}

@Preview
@Composable
private fun MozzartScreenPreview() {
    val mockState = createMockMozzartUiState()
    MozzartTheme {
        MozzartScreen(uiState = mockState) {}
    }
}