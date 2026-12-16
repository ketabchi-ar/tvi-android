package ir.tvi.app.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import ir.tvi.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

interface TviApiService {

    @GET("shows")
    suspend fun getShows(@Query("compact") compact: Int = 1): List<ShowDto>

    @GET("upcoming")
    suspend fun getUpcoming(@Query("user_id") userId: String): UpcomingResponse

    @GET("movies/status")
    suspend fun getMovieStatus(@Query("user_id") userId: String): MovieStatusResponse

    @POST("movies/action")
    suspend fun movieAction(@Body payload: MovieActionPayload): MovieActionResponse

    @GET("shows/smart-search")
    suspend fun smartSearch(
        @Query("q") query: String,
        @Query("user_id") userId: String = "",
        @Query("force_remote") forceRemote: Boolean = false
    ): SmartSearchResponse

    @GET("shows/{id}")
    suspend fun getShowDetails(@Path("id") showId: Int): ShowDto

    @GET("watchlist")
    suspend fun getWatchlist(@Query("user_id") userId: String): List<WatchlistItemDto>

    @POST("auth/request-otp")
    suspend fun requestOtp(@Body payload: RequestOtpPayload): AuthResponse

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body payload: VerifyOtpPayload): AuthResponse

    @POST("auth/google")
    suspend fun googleAuth(@Body payload: GoogleAuthPayload): AuthResponse

    @GET("lists")
    suspend fun getUserLists(@Query("user_id") userId: String): UserListsResponse

    @POST("lists")
    suspend fun createList(@Body payload: CreateListPayload): CreateListResponse

    @GET("lists/{id}")
    suspend fun getListDetail(@Path("id") listId: Int): UserListDetailDto

    @GET("lists/by-path/{username}/{slug}")
    suspend fun getListByPath(
        @Path("username") username: String,
        @Path("slug") slug: String
    ): UserListDetailDto

    @POST("lists/{id}/items")
    suspend fun modifyListItem(
        @Path("id") listId: Int,
        @Body payload: ListItemActionPayload
    ): CreateListResponse

    @PATCH("lists/{id}")
    suspend fun updateList(
        @Path("id") listId: Int,
        @Body payload: CreateListPayload
    ): CreateListResponse

    @DELETE("lists/{id}")
    suspend fun deleteList(
        @Path("id") listId: Int,
        @Query("user_id") userId: String
    ): CreateListResponse

    @GET("favorites")
    suspend fun getFavorites(@Query("user_id") userId: String): UserListDetailDto

    @POST("favorites/toggle")
    suspend fun toggleFavorite(@Body payload: FavoriteTogglePayload): FavoriteToggleResponse

    @GET("stats")
    suspend fun getStats(@Query("user_id") userId: String): UserStatsResponse

    @GET("user/watched")
    suspend fun getWatchedHistory(@Query("user_id") userId: String): WatchedHistoryResponse

    @GET("user/mcp-token")
    suspend fun getMcpToken(@Query("user_id") userId: String): McpTokenResponse

    @POST("user/mcp-token/rotate")
    suspend fun rotateMcpToken(@Body payload: McpTokenRotatePayload): McpTokenResponse

    @GET("client-config")
    suspend fun getClientConfig(): ClientConfigResponse

    @GET("profile/username/check")
    suspend fun checkUsername(
        @Query("username") username: String,
        @Query("user_id") userId: String? = null
    ): UsernameCheckResponse

    @POST("profile/username")
    suspend fun updateUsername(@Body payload: UsernameUpdatePayload): UsernameUpdateResponse

    companion object {
        @Volatile
        var authToken: String = ""

        @Volatile
        var onUnauthorized: (() -> Unit)? = null

        private val json = Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }

        fun create(): TviApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = if (BuildConfig.DEBUG) {
                    HttpLoggingInterceptor.Level.BASIC
                } else {
                    HttpLoggingInterceptor.Level.NONE
                }
            }
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val builder = chain.request().newBuilder()
                        .header("X-TVI-Client", "android")
                    val tok = authToken
                    if (tok.isNotBlank() && chain.request().header("Authorization") == null) {
                        builder.header("Authorization", "Bearer $tok")
                    }
                    val response = chain.proceed(builder.build())
                    if (response.code == 401 && tok.isNotBlank()) {
                        authToken = ""
                        onUnauthorized?.invoke()
                    }
                    response
                }
                .addInterceptor(logging)
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BuildConfig.API_BASE_URL)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(TviApiService::class.java)
        }

        fun mediaUrl(raw: String?): String? {
            if (raw.isNullOrBlank()) return null
            if (raw.startsWith("/api/")) return "${BuildConfig.MEDIA_BASE_URL}$raw"
            val encoded = URLEncoder.encode(raw, "UTF-8")
            return "${BuildConfig.API_BASE_URL}image-cache?url=$encoded"
        }
    }
}
