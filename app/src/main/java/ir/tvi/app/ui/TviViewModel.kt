package ir.tvi.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.tvi.app.data.local.SessionStore
import ir.tvi.app.data.local.UserSession
import ir.tvi.app.data.remote.CreateListPayload
import ir.tvi.app.data.remote.FavoriteTogglePayload
import ir.tvi.app.data.remote.ListItemActionPayload
import ir.tvi.app.data.remote.McpTokenRotatePayload
import ir.tvi.app.data.remote.MovieActionPayload
import ir.tvi.app.data.remote.RequestOtpPayload
import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.data.remote.UpcomingResponse
import ir.tvi.app.data.remote.UserListDetailDto
import ir.tvi.app.data.remote.UserListSummaryDto
import ir.tvi.app.data.remote.UserStatsResponse
import ir.tvi.app.data.remote.UsernameCheckResponse
import ir.tvi.app.data.remote.UsernameUpdatePayload
import ir.tvi.app.data.remote.VerifyOtpPayload
import ir.tvi.app.data.remote.WatchedHistoryResponse
import ir.tvi.app.data.remote.WatchlistItemDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TviViewModel(application: Application) : AndroidViewModel(application) {
    private val api = TviApiService.create()
    private val sessionStore = SessionStore(application)

    val session: StateFlow<UserSession> = sessionStore.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSession())

    private val _shows = MutableStateFlow<List<ShowDto>>(emptyList())
    val shows: StateFlow<List<ShowDto>> = _shows.asStateFlow()

    private val _exploreLoading = MutableStateFlow(false)
    val exploreLoading: StateFlow<Boolean> = _exploreLoading.asStateFlow()

    private val _exploreError = MutableStateFlow<String?>(null)
    val exploreError: StateFlow<String?> = _exploreError.asStateFlow()

    private val _upcoming = MutableStateFlow<UpcomingResponse?>(null)
    val upcoming: StateFlow<UpcomingResponse?> = _upcoming.asStateFlow()

    private val _upcomingLoading = MutableStateFlow(false)
    val upcomingLoading: StateFlow<Boolean> = _upcomingLoading.asStateFlow()

    private val _movieWatchlistIds = MutableStateFlow<Set<Int>>(emptySet())
    val movieWatchlistIds: StateFlow<Set<Int>> = _movieWatchlistIds.asStateFlow()

    private val _movieWatchedIds = MutableStateFlow<Set<Int>>(emptySet())
    val movieWatchedIds: StateFlow<Set<Int>> = _movieWatchedIds.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<ShowDto>>(emptyList())
    val searchResults: StateFlow<List<ShowDto>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchMessage = MutableStateFlow<String?>(null)
    val searchMessage: StateFlow<String?> = _searchMessage.asStateFlow()

    private val _watchlist = MutableStateFlow<List<WatchlistItemDto>>(emptyList())
    val watchlist: StateFlow<List<WatchlistItemDto>> = _watchlist.asStateFlow()

    private val _selectedShow = MutableStateFlow<ShowDto?>(null)
    val selectedShow: StateFlow<ShowDto?> = _selectedShow.asStateFlow()

    private val _userLists = MutableStateFlow<List<UserListSummaryDto>>(emptyList())
    val userLists: StateFlow<List<UserListSummaryDto>> = _userLists.asStateFlow()

    private val _selectedList = MutableStateFlow<UserListDetailDto?>(null)
    val selectedList: StateFlow<UserListDetailDto?> = _selectedList.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private val _userStats = MutableStateFlow<UserStatsResponse?>(null)
    val userStats: StateFlow<UserStatsResponse?> = _userStats.asStateFlow()

    private val _watchedHistory = MutableStateFlow<WatchedHistoryResponse?>(null)
    val watchedHistory: StateFlow<WatchedHistoryResponse?> = _watchedHistory.asStateFlow()

    private val _mcpToken = MutableStateFlow<String?>(null)
    val mcpToken: StateFlow<String?> = _mcpToken.asStateFlow()

    private val _showCatalogCounts = MutableStateFlow(false)
    val showCatalogCounts: StateFlow<Boolean> = _showCatalogCounts.asStateFlow()

    private val _usernameCheck = MutableStateFlow<UsernameCheckResponse?>(null)
    val usernameCheck: StateFlow<UsernameCheckResponse?> = _usernameCheck.asStateFlow()

    private val _usernameSaveError = MutableStateFlow<String?>(null)
    val usernameSaveError: StateFlow<String?> = _usernameSaveError.asStateFlow()

    private var searchJob: Job? = null
    private var usernameCheckJob: Job? = null

    init {
        TviApiService.onUnauthorized = {
            signOut()
        }
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { s ->
                TviApiService.authToken = s.jwtToken
            }
        }
        loadExplore()
    }

    fun loadExplore() {
        viewModelScope.launch {
            _exploreLoading.value = true
            _exploreError.value = null
            try {
                _showCatalogCounts.value = api.getClientConfig().showCatalogCounts
            } catch (_: Exception) {
            }
            try {
                _shows.value = api.getShows()
            } catch (e: Exception) {
                _exploreError.value = e.message ?: "Network error"
            } finally {
                _exploreLoading.value = false
            }
        }
    }

    fun loadUpcoming() {
        viewModelScope.launch {
            _upcomingLoading.value = true
            try {
                _upcoming.value = api.getUpcoming(session.value.userId)
            } catch (_: Exception) {
            } finally {
                _upcomingLoading.value = false
            }
        }
    }

    fun loadMovieStatus() {
        val uid = session.value.userId
        if (uid.isBlank()) {
            _movieWatchlistIds.value = emptySet()
            _movieWatchedIds.value = emptySet()
            return
        }
        viewModelScope.launch {
            try {
                val res = api.getMovieStatus(uid)
                _movieWatchlistIds.value = res.watchlist.toSet()
                _movieWatchedIds.value = res.watched.toSet()
            } catch (_: Exception) {
            }
        }
    }

    fun toggleMovieAction(movieId: Int, action: String) {
        val uid = session.value.userId
        if (uid.isBlank()) {
            _actionMessage.value = stringsFor(session.value.lang).signInForWatchlist
            return
        }
        viewModelScope.launch {
            try {
                api.movieAction(MovieActionPayload(uid, movieId, action))
                loadMovieStatus()
            } catch (e: Exception) {
                _actionMessage.value = e.message
            }
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            sessionStore.setLanguage(lang)
        }
    }

    fun onSearchQueryChanged(query: String, forceRemote: Boolean = false) {
        _searchQuery.value = query
        searchJob?.cancel()
        val s = stringsFor(session.value.lang)
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            _searchMessage.value = if (trimmed.isEmpty()) null else s.minCharsHint
            return
        }
        searchJob = viewModelScope.launch {
            if (!forceRemote) delay(350)
            _isSearching.value = true
            _searchMessage.value = null
            try {
                val res = api.smartSearch(trimmed, session.value.userId, forceRemote = forceRemote)
                _searchResults.value = res.results
                if (res.results.isEmpty()) {
                    _searchMessage.value = when (res.source) {
                        "quota_exceeded" -> s.quotaExceeded
                        else -> s.noResults
                    }
                }
            } catch (e: Exception) {
                _searchMessage.value = e.message ?: "Network error"
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun loadWatchlist() {
        val uid = session.value.userId
        if (uid.isBlank()) {
            _watchlist.value = emptyList()
            _userLists.value = emptyList()
            return
        }
        viewModelScope.launch {
            try {
                _watchlist.value = api.getWatchlist(uid)
            } catch (_: Exception) {
            }
            loadUserLists()
        }
    }

    fun loadUserLists() {
        val uid = session.value.userId
        if (uid.isBlank()) {
            _userLists.value = emptyList()
            return
        }
        viewModelScope.launch {
            try {
                // Ensure Favorites list exists
                runCatching { api.getFavorites(uid) }
                _userLists.value = api.getUserLists(uid).lists
            } catch (_: Exception) {
            }
        }
    }

    fun createUserList(title: String, description: String = "", addShowId: Int? = null) {
        val uid = session.value.userId
        if (uid.isBlank() || title.isBlank()) return
        viewModelScope.launch {
            try {
                val created = api.createList(CreateListPayload(uid, title.trim(), description.trim()))
                if (addShowId != null && created.listId != null) {
                    api.modifyListItem(created.listId, ListItemActionPayload(uid, addShowId, "add"))
                }
                _actionMessage.value = if (session.value.lang == "fa") "لیست ساخته شد" else "List created"
                loadUserLists()
            } catch (e: Exception) {
                _actionMessage.value = e.message
            }
        }
    }

    fun updateUserList(listId: Int, title: String, description: String = "") {
        val uid = session.value.userId
        if (uid.isBlank() || title.isBlank()) return
        viewModelScope.launch {
            try {
                api.updateList(listId, CreateListPayload(uid, title.trim(), description.trim()))
                _actionMessage.value = if (session.value.lang == "fa") "لیست ویرایش شد" else "List updated"
                loadUserLists()
            } catch (e: Exception) {
                _actionMessage.value = e.message
            }
        }
    }

    fun deleteUserList(listId: Int) {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                api.deleteList(listId, uid)
                loadUserLists()
            } catch (_: Exception) {
            }
        }
    }

    fun addToCustomList(listId: Int, showId: Int) {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                api.modifyListItem(listId, ListItemActionPayload(uid, showId, "add"))
                _actionMessage.value = if (session.value.lang == "fa") "به لیست اضافه شد" else "Added to list"
                loadUserLists()
            } catch (e: Exception) {
                _actionMessage.value = e.message
            }
        }
    }

    fun removeFromCustomList(listId: Int, showId: Int) {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                api.modifyListItem(listId, ListItemActionPayload(uid, showId, "remove"))
                loadListDetail(listId)
                loadUserLists()
            } catch (_: Exception) {
            }
        }
    }

    fun toggleFavorite(showId: Int) {
        val uid = session.value.userId
        if (uid.isBlank()) {
            _actionMessage.value = stringsFor(session.value.lang).signInForWatchlist
            return
        }
        viewModelScope.launch {
            try {
                val res = api.toggleFavorite(FavoriteTogglePayload(uid, showId, "toggle"))
                _actionMessage.value = if (res.isFavorite) {
                    if (session.value.lang == "fa") "به موردعلاقه‌ها اضافه شد ❤️" else "Added to Favorites ❤️"
                } else {
                    if (session.value.lang == "fa") "از موردعلاقه‌ها حذف شد" else "Removed from Favorites"
                }
                loadUserLists()
            } catch (e: Exception) {
                _actionMessage.value = e.message
            }
        }
    }

    fun loadListDetail(listId: Int) {
        _selectedList.value = null
        viewModelScope.launch {
            try {
                _selectedList.value = api.getListDetail(listId)
            } catch (_: Exception) {
            }
        }
    }

    fun loadListByPath(username: String, slug: String) {
        _selectedList.value = null
        viewModelScope.launch {
            try {
                _selectedList.value = api.getListByPath(username, slug)
            } catch (_: Exception) {
            }
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun loadShowDetail(showId: Int) {
        _selectedShow.value = null
        viewModelScope.launch {
            try {
                _selectedShow.value = api.getShowDetails(showId)
            } catch (_: Exception) {
            }
        }
    }

    fun requestOtp(identifier: String) {
        viewModelScope.launch {
            _authMessage.value = null
            try {
                val method = if (identifier.contains("@")) "email" else "sms"
                val res = api.requestOtp(RequestOtpPayload(identifier.trim(), method))
                _otpSent.value = true
                _authMessage.value = res.message ?: "کد تایید ارسال شد"
            } catch (e: Exception) {
                _authMessage.value = "ارسال کد ناموفق بود: ${e.message}"
            }
        }
    }

    fun verifyOtp(identifier: String, code: String) {
        viewModelScope.launch {
            _authMessage.value = null
            try {
                val res = api.verifyOtp(VerifyOtpPayload(identifier.trim(), code.trim()))
                val token = res.token.orEmpty()
                val uid = res.userId.orEmpty()
                if (token.isNotBlank() && uid.isNotBlank()) {
                    TviApiService.authToken = token
                    sessionStore.saveSession(uid, res.username ?: identifier, token)
                    _otpSent.value = false
                    _authMessage.value = "خوش آمدید!"
                    loadWatchlist()
                } else {
                    _authMessage.value = res.message ?: "کد نامعتبر است"
                }
            } catch (e: Exception) {
                _authMessage.value = "تایید کد ناموفق بود: ${e.message}"
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            TviApiService.authToken = ""
            sessionStore.clearSession()
            _watchlist.value = emptyList()
            _userLists.value = emptyList()
            _userStats.value = null
            _watchedHistory.value = null
            _mcpToken.value = null
            _authMessage.value = null
        }
    }

    fun loadProfileStats() {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                val stats = api.getStats(uid)
                _userStats.value = stats
                if (stats.username.isNotBlank() && stats.username != session.value.username) {
                    sessionStore.updateUsername(stats.username)
                }
            } catch (_: Exception) {
            }
        }
    }

    fun clearUsernameState() {
        _usernameCheck.value = null
        _usernameSaveError.value = null
    }

    fun checkUsernameAvailability(raw: String) {
        val clean = raw.trim().lowercase().removePrefix("@")
        usernameCheckJob?.cancel()
        if (clean.isBlank()) {
            _usernameCheck.value = null
            return
        }
        usernameCheckJob = viewModelScope.launch {
            delay(250)
            try {
                _usernameCheck.value = api.checkUsername(clean, session.value.userId)
            } catch (_: Exception) {
            }
        }
    }

    fun updateUsername(raw: String, onSuccess: () -> Unit) {
        val uid = session.value.userId
        if (uid.isBlank()) return
        val clean = raw.trim().lowercase().removePrefix("@")
        viewModelScope.launch {
            _usernameSaveError.value = null
            try {
                val res = api.updateUsername(UsernameUpdatePayload(uid, clean))
                if (res.success && res.username.isNotBlank()) {
                    sessionStore.updateUsername(res.username)
                    loadProfileStats()
                    onSuccess()
                } else {
                    _usernameSaveError.value = res.error ?: "Invalid username"
                }
            } catch (e: Exception) {
                _usernameSaveError.value = e.message ?: "Failed to update username"
            }
        }
    }

    fun loadWatchedHistory() {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                _watchedHistory.value = api.getWatchedHistory(uid)
            } catch (_: Exception) {
            }
        }
    }

    fun loadMcpToken() {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                val res = api.getMcpToken(uid)
                if (res.mcpToken.isNotBlank()) _mcpToken.value = res.mcpToken
            } catch (_: Exception) {
            }
        }
    }

    fun rotateMcpToken() {
        val uid = session.value.userId
        if (uid.isBlank()) return
        viewModelScope.launch {
            try {
                val res = api.rotateMcpToken(McpTokenRotatePayload(uid))
                if (res.mcpToken.isNotBlank()) _mcpToken.value = res.mcpToken
            } catch (_: Exception) {
            }
        }
    }
}
