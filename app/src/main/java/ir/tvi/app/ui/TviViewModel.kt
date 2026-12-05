package ir.tvi.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ir.tvi.app.data.local.SessionStore
import ir.tvi.app.data.local.UserSession
import ir.tvi.app.data.remote.RequestOtpPayload
import ir.tvi.app.data.remote.ShowDto
import ir.tvi.app.data.remote.TviApiService
import ir.tvi.app.data.remote.VerifyOtpPayload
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

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private val _otpSent = MutableStateFlow(false)
    val otpSent: StateFlow<Boolean> = _otpSent.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadExplore()
    }

    fun loadExplore() {
        viewModelScope.launch {
            try {
                _shows.value = api.getShows()
            } catch (_: Exception) {
            }
        }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch {
            sessionStore.setLanguage(lang)
        }
    }

    fun onSearchQueryChanged(query: String) {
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
            delay(350)
            _isSearching.value = true
            _searchMessage.value = null
            try {
                val res = api.smartSearch(trimmed, session.value.userId)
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
            return
        }
        viewModelScope.launch {
            try {
                _watchlist.value = api.getWatchlist(uid)
            } catch (_: Exception) {
            }
        }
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
            sessionStore.clearSession()
            _watchlist.value = emptyList()
            _authMessage.value = null
        }
    }
}
