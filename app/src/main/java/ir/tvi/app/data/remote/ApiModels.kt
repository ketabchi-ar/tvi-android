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
