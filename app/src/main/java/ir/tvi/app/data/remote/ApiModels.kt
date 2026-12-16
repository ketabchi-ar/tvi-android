package ir.tvi.app.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ShowDto(
    val id: Int,
    val title: String,
    @SerialName("title_fa") val titleFa: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("network_name") val networkName: String? = null,
    val overview: String? = null,
    @SerialName("overview_fa") val overviewFa: String = "",
    val status: String? = null,
    val genre: String? = null,
    @SerialName("episode_runtime_minutes") val episodeRuntimeMinutes: Int? = 50,
    @SerialName("imdb_rating") val imdbRating: Double? = null,
    @SerialName("release_year") val releaseYear: Int? = null,
    @SerialName("catalog_tags") val catalogTags: String = "",
    @SerialName("imdb_rank") val imdbRank: Int? = null,
    val episodes: List<EpisodeDto> = emptyList()
)

@Serializable
data class EpisodeDto(
    val id: Int,
    @SerialName("show_id") val showId: Int,
    @SerialName("season_number") val seasonNumber: Int,
    @SerialName("episode_number") val episodeNumber: Int,
    val title: String,
    @SerialName("air_date") val airDate: String = "",
    @SerialName("runtime_minutes") val runtimeMinutes: Int? = 50,
    val overview: String? = null
)

@Serializable
data class SmartSearchResponse(
    val results: List<ShowDto> = emptyList(),
    val source: String = "local",
    val limit: Int? = null
)

@Serializable
data class RequestOtpPayload(
    val identifier: String,
    val method: String = "email"
)

@Serializable
data class VerifyOtpPayload(
    val identifier: String,
    val code: String
)

@Serializable
data class GoogleAuthPayload(
    val credential: String
)

@Serializable
data class AuthResponse(
    val token: String? = null,
    @SerialName("user_id") val userId: String? = null,
    val username: String? = null,
    val message: String? = null
)

@Serializable
data class WatchlistItemDto(
    @SerialName("show_id") val showId: Int? = null,
    val id: Int? = null,
    val title: String? = null,
    @SerialName("title_fa") val titleFa: String? = null,
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("network_name") val networkName: String? = null,
    val status: String? = null
)

@Serializable
data class UserListSummaryDto(
    val id: Int,
    @SerialName("user_id") val userId: String = "",
    val username: String = "",
    val title: String,
    val description: String = "",
    val slug: String = "",
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("item_count") val itemCount: Int = 0,
    @SerialName("share_path") val sharePath: String = "",
    @SerialName("share_url") val shareUrl: String = ""
)

@Serializable
data class UserListsResponse(
    val lists: List<UserListSummaryDto> = emptyList()
)

@Serializable
data class UserListDetailDto(
    val id: Int,
    @SerialName("user_id") val userId: String = "",
    val username: String = "",
    val title: String = "",
    val description: String = "",
    val slug: String = "",
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    @SerialName("share_path") val sharePath: String = "",
    @SerialName("share_url") val shareUrl: String = "",
    val items: List<ShowDto> = emptyList()
)

@Serializable
data class CreateListPayload(
    @SerialName("user_id") val userId: String,
    val title: String,
    val description: String = ""
)

@Serializable
data class CreateListResponse(
    val success: Boolean = false,
    @SerialName("list_id") val listId: Int? = null,
    val slug: String = "",
    @SerialName("share_path") val sharePath: String = "",
    @SerialName("share_url") val shareUrl: String = ""
)

@Serializable
data class ListItemActionPayload(
    @SerialName("user_id") val userId: String,
    @SerialName("show_id") val showId: Int,
    val action: String = "add"
)

@Serializable
data class FavoriteTogglePayload(
    @SerialName("user_id") val userId: String,
    @SerialName("show_id") val showId: Int,
    val action: String = "toggle"
)

@Serializable
data class FavoriteToggleResponse(
    val success: Boolean = false,
    @SerialName("list_id") val listId: Int? = null,
    @SerialName("show_id") val showId: Int? = null,
    @SerialName("is_favorite") val isFavorite: Boolean = false,
    val slug: String = "",
    @SerialName("share_path") val sharePath: String = "",
    @SerialName("share_url") val shareUrl: String = ""
)

@Serializable
data class AchievementDto(
    val id: String = "",
    val category: String = "",
    val icon: String = "",
    val title: String = "",
    @SerialName("title_fa") val titleFa: String = "",
    val desc: String = "",
    @SerialName("desc_fa") val descFa: String = "",
    val current: Int = 0,
    val target: Int = 1,
    val remaining: Int = 0,
    val percent: Int = 0,
    val unlocked: Boolean = false
)

@Serializable
data class UserStatsResponse(
    val username: String = "",
    @SerialName("total_minutes") val totalMinutes: Int = 0,
    val months: Int = 0,
    val days: Int = 0,
    val hours: Int = 0,
    @SerialName("total_episodes") val totalEpisodes: Int = 0,
    @SerialName("total_movies") val totalMovies: Int = 0,
    @SerialName("total_ratings") val totalRatings: Int = 0,
    val achievements: List<AchievementDto> = emptyList()
)

@Serializable
data class WatchedSeriesDto(
    @SerialName("show_id") val showId: Int,
    val title: String,
    @SerialName("title_fa") val titleFa: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("network_name") val networkName: String? = null,
    @SerialName("watched_episodes") val watchedEpisodes: Int = 0,
    @SerialName("total_episodes") val totalEpisodes: Int = 0
)

@Serializable
data class WatchedMovieDto(
    @SerialName("show_id") val showId: Int,
    val title: String,
    @SerialName("title_fa") val titleFa: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("release_year") val releaseYear: Int? = null,
    @SerialName("episode_runtime_minutes") val runtimeMinutes: Int? = null,
    @SerialName("imdb_rating") val imdbRating: Double? = null
)

@Serializable
data class WatchedHistoryResponse(
    val series: List<WatchedSeriesDto> = emptyList(),
    val movies: List<WatchedMovieDto> = emptyList()
)

@Serializable
data class McpTokenResponse(
    val success: Boolean = false,
    @SerialName("mcp_token") val mcpToken: String = ""
)

@Serializable
data class McpTokenRotatePayload(
    @SerialName("user_id") val userId: String
)

@Serializable
data class ClientConfigResponse(
    @SerialName("show_catalog_counts") val showCatalogCounts: Boolean = false,
    @SerialName("show_verified_subtitles") val showVerifiedSubtitles: Boolean = false
)

@Serializable
data class UsernameCheckResponse(
    val available: Boolean = false,
    val username: String = "",
    val error: String? = null
)

@Serializable
data class UsernameUpdatePayload(
    @SerialName("user_id") val userId: String,
    val username: String
)

@Serializable
data class UsernameUpdateResponse(
    val success: Boolean = false,
    val username: String = "",
    val error: String? = null
)

@Serializable
data class UpcomingItemDto(
    @SerialName("show_id") val showId: Int,
    @SerialName("show_title") val showTitle: String = "",
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("network_name") val networkName: String? = null,
    @SerialName("episode_id") val episodeId: Int? = null,
    @SerialName("season_number") val seasonNumber: Int = 0,
    @SerialName("episode_number") val episodeNumber: Int = 0,
    @SerialName("episode_title") val episodeTitle: String = "",
    @SerialName("air_date") val airDate: String = "",
    @SerialName("runtime_minutes") val runtimeMinutes: Int? = null
)

@Serializable
data class UpcomingResponse(
    val scope: String = "global",
    val today: List<UpcomingItemDto> = emptyList(),
    @SerialName("this_week") val thisWeek: List<UpcomingItemDto> = emptyList(),
    val later: List<UpcomingItemDto> = emptyList()
)

@Serializable
data class MovieStatusResponse(
    val watched: List<Int> = emptyList(),
    val watchlist: List<Int> = emptyList()
)

@Serializable
data class MovieActionPayload(
    @SerialName("user_id") val userId: String,
    @SerialName("movie_id") val movieId: Int,
    val action: String
)

@Serializable
data class MovieActionResponse(
    val success: Boolean = false
)
