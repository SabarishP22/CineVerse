package com.kmp.cineverse.presentation.state

import kotlin.math.absoluteValue

data class EpisodeUiModel(
    val id: String,
    val number: Int,
    val title: String,
    val thumbnailUrl: String?,
    val progress: Float,
)

data class SeasonUiModel(
    val number: Int,
    val label: String,
    val episodes: List<EpisodeUiModel>,
)

private val episodeTitlePrefixes = listOf(
    "The Arrival", "First Blood", "Dark Awakening", "Shadow Hunt",
    "Final Stand", "Lost Kingdom", "Rising Storm", "Last Hope",
    "Hidden Truth", "Breaking Point",
)

fun MovieUiModel.generateSeasons(seasonCount: Int = 5, episodesPerSeason: Int = 6): List<SeasonUiModel> {
    val hash = id.hashCode().absoluteValue
    val actualSeasons = (hash % 3) + 3
    return (1..actualSeasons.coerceAtMost(seasonCount)).map { seasonNum ->
        SeasonUiModel(
            number = seasonNum,
            label = "Season $seasonNum",
            episodes = (1..episodesPerSeason).map { epNum ->
                val titleIdx = (hash + seasonNum * 7 + epNum) % episodeTitlePrefixes.size
                val progress = if (seasonNum == 1 && epNum <= 2) {
                    ((hash + epNum * 17) % 80 + 10) / 100f
                } else {
                    0f
                }
                EpisodeUiModel(
                    id = "${id}_s${seasonNum}_e$epNum",
                    number = epNum,
                    title = "Episode $epNum: ${episodeTitlePrefixes[titleIdx]}",
                    thumbnailUrl = backdropUrl ?: posterUrl,
                    progress = progress,
                )
            },
        )
    }
}

fun MovieUiModel.estimateSeasonCount(): String {
    val count = (id.hashCode().absoluteValue % 60) + 12
    return "$count Seasons"
}

fun MovieUiModel.contentTypeLabel(): String = when {
    language.contains("ja", ignoreCase = true) ||
        language.contains("ko", ignoreCase = true) ||
        title.any { it.code > 0x3000 } -> "Anime"
    language.contains("en", ignoreCase = true) -> "TV Show"
    else -> "Movie"
}
