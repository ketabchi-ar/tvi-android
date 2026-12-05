package ir.tvi.app.data.remote

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import ir.tvi.app.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

interface TviApiService {

    @GET("shows")
    suspend fun getShows(): List<ShowDto>

    @GET("shows/smart-search")
    suspend fun smartSearch(
        @Query("q") query: String,
        @Query("user_id") userId: String = ""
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

    companion object {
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
