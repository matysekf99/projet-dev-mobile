package com.example.seriestrack.ui.detail

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.text.HtmlCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.seriestrack.R
import com.example.seriestrack.data.model.Countdown
import com.example.seriestrack.data.model.Episode
import com.example.seriestrack.data.model.ShowDetails
import com.example.seriestrack.ui.components.ErrorView
import com.example.seriestrack.ui.components.LoadingView
import com.example.seriestrack.ui.theme.SeriesTrackTheme

/** Écran 2 : reçoit uniquement des lambdas (jamais le NavController). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ShowDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text((uiState as? ShowDetailUiState.Success)?.show?.name.orEmpty())
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(Modifier.padding(innerPadding).fillMaxSize()) {
            when (val state = uiState) {
                is ShowDetailUiState.Loading -> LoadingView()
                is ShowDetailUiState.Error -> ErrorView(onRetry = viewModel::retry)
                is ShowDetailUiState.Success -> ShowDetailContent(show = state.show)
            }
        }
    }
}

/** Toute la fiche défile dans une seule LazyColumn. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ShowDetailContent(
    show: ShowDetails,
    modifier: Modifier = Modifier
) {
    // Description sans balises HTML
    val description = remember(show.description) {
        HtmlCompat.fromHtml(show.description.orEmpty(), HtmlCompat.FROM_HTML_MODE_LEGACY)
            .toString()
            .trim()
    }
    // Épisodes groupés par saison, dans l'ordre
    val seasons = remember(show.episodes) {
        show.episodes.orEmpty().groupBy { it.season }.toSortedMap().toList()
    }
    val unknown = stringResource(R.string.detail_unknown)

    LazyColumn(modifier = modifier.fillMaxSize()) {
        // Image principale
        item {
            AsyncImage(
                model = show.imagePath,
                contentDescription = stringResource(R.string.detail_image, show.name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        // Infos principales
        item {
            val rating = show.rating?.toDoubleOrNull()?.let { "%.1f".format(it) } ?: unknown
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(show.name, style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = listOfNotNull(show.network, show.country, show.status)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(
                        R.string.detail_start,
                        show.startDate?.takeIf { it.isNotBlank() } ?: unknown
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(
                        R.string.detail_end,
                        show.endDate?.takeIf { it.isNotBlank() }
                            ?: stringResource(R.string.detail_ongoing)
                    ),
                    style = MaterialTheme.typography.bodyMedium
                )
                if (show.runtime != null) {
                    Text(
                        text = stringResource(R.string.detail_runtime, show.runtime),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = stringResource(R.string.detail_rating, rating),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Genres en puces
        val genres = show.genres.orEmpty()
        if (genres.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(genres) { genre ->
                        AssistChip(onClick = {}, label = { Text(genre) })
                    }
                }
            }
        }

        // Description
        if (description.isNotEmpty()) {
            item {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        // Prochain épisode (si countdown non null)
        show.countdown?.let { next ->
            item {
                NextEpisodeCard(
                    countdown = next,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Galerie
        val pictures = show.pictures.orEmpty()
        if (pictures.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(pictures) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = stringResource(R.string.detail_gallery_image),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(200.dp)
                                .height(120.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }
            }
        }

        // Épisodes : un stickyHeader par saison
        seasons.forEach { (season, episodes) ->
            stickyHeader(key = "season-$season") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.detail_season, season),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }
            itemsIndexed(
                items = episodes,
                key = { index, _ -> "episode-$season-$index" }
            ) { _, episode ->
                EpisodeRow(episode)
            }
        }
    }
}

@Composable
private fun NextEpisodeCard(countdown: Countdown, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.detail_next_episode),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(
                    R.string.detail_next_episode_info,
                    countdown.season,
                    countdown.episode,
                    countdown.name.orEmpty()
                ),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = countdown.airDate.orEmpty(),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            R.string.detail_episode_line,
            episode.episode,
            episode.name.orEmpty()
        ),
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun ShowDetailPreview() {
    SeriesTrackTheme {
        ShowDetailContent(
            show = ShowDetails(
                id = 1,
                name = "The Flash",
                permalink = "the-flash",
                description = "Un <b>scientifique</b> de la police devient le plus rapide du monde.",
                startDate = "2014-10-07",
                endDate = null,
                country = "US",
                status = "Running",
                runtime = 60,
                network = "The CW",
                youtubeLink = null,
                imagePath = null,
                rating = "9.3028",
                countdown = Countdown(2, 12, "Episode 12", "2026-12-19 09:25:00"),
                genres = listOf("Drama", "Action", "Science-Fiction"),
                pictures = emptyList(),
                episodes = listOf(
                    Episode(1, 1, "Pilot", "2014-10-08 00:00:00"),
                    Episode(1, 2, "Fastest Man Alive", "2014-10-15 00:00:00"),
                    Episode(2, 1, "The Man Who Saved Central City", "2015-10-06 00:00:00")
                )
            )
        )
    }
}
