package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AnimeCatalog
import com.example.data.model.AnimeSeries
import com.example.data.model.Episode
import com.example.data.model.SeriesCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserReview
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.example.data.repository.FirestoreRepository
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AniDonghuaUiState(
    val currentUserProfile: UserProfile? = null,
    val watchlist: List<WatchlistItem> = emptyList(),
    val watchHistory: List<WatchHistoryItem> = emptyList(),
    val selectedSeries: AnimeSeries? = null,
    val currentPlayingEpisode: Episode? = null,
    val reviews: List<UserReview> = emptyList(),
    val levelUpCelebration: Pair<Int, String>? = null, // (newLevel, newTitle)
    val searchQuery: String = "",
    val selectedCategory: SeriesCategory = SeriesCategory.ALL,
    val snackbarMessage: String? = null,
    val isEditProfileOpen: Boolean = false
)

class AniDonghuaViewModel(
    private val repository: FirestoreRepository
) : ViewModel() {

    private val auth = Firebase.auth
    private val _currentUserId = MutableStateFlow(auth.currentUser?.uid ?: "")

    private val _selectedSeries = MutableStateFlow<AnimeSeries?>(null)
    private val _currentEpisode = MutableStateFlow<Episode?>(null)
    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow(SeriesCategory.ALL)
    private val _levelUpCelebration = MutableStateFlow<Pair<Int, String>?>(null)
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    private val _isEditProfileOpen = MutableStateFlow(false)

    // Dynamic firestore flows based on authenticated user
    private val profileFlow = _currentUserId.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(null) else repository.observeUserProfile(uid)
    }

    private val watchlistFlow = _currentUserId.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else repository.observeWatchlist(uid)
    }

    private val historyFlow = _currentUserId.flatMapLatest { uid ->
        if (uid.isBlank()) flowOf(emptyList()) else repository.observeWatchHistory(uid)
    }

    private val reviewsFlow = _selectedSeries.flatMapLatest { series ->
        if (series == null) flowOf(emptyList()) else repository.observeReviews(series.id)
    }

    val uiState: StateFlow<AniDonghuaUiState> = combine(
        profileFlow,
        watchlistFlow,
        historyFlow,
        reviewsFlow,
        _selectedSeries,
        _currentEpisode,
        _levelUpCelebration,
        _searchQuery,
        _selectedCategory,
        _snackbarMessage,
        _isEditProfileOpen
    ) { args: Array<Any?> ->
        @Suppress("UNCHECKED_CAST")
        AniDonghuaUiState(
            currentUserProfile = args[0] as? UserProfile,
            watchlist = (args[1] as? List<WatchlistItem>) ?: emptyList(),
            watchHistory = (args[2] as? List<WatchHistoryItem>) ?: emptyList(),
            reviews = (args[3] as? List<UserReview>) ?: emptyList(),
            selectedSeries = args[4] as? AnimeSeries,
            currentPlayingEpisode = args[5] as? Episode,
            levelUpCelebration = args[6] as? Pair<Int, String>,
            searchQuery = (args[7] as? String) ?: "",
            selectedCategory = (args[8] as? SeriesCategory) ?: SeriesCategory.ALL,
            snackbarMessage = args[9] as? String,
            isEditProfileOpen = (args[10] as? Boolean) ?: false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AniDonghuaUiState()
    )

    init {
        auth.currentUser?.let { user ->
            onUserAuthenticated(user.uid, user.email ?: "", user.displayName ?: "Wibu Pengelana")
        }
    }

    fun onUserAuthenticated(uid: String, email: String, displayName: String) {
        _currentUserId.value = uid
        viewModelScope.launch {
            repository.getOrCreateUserProfile(uid, email, displayName)
        }
    }

    fun selectSeries(series: AnimeSeries?) {
        _selectedSeries.value = series
    }

    fun playEpisode(series: AnimeSeries, episode: Episode) {
        _selectedSeries.value = series
        _currentEpisode.value = episode
        // Award EXP when watching an episode!
        val uid = _currentUserId.value
        if (uid.isNotBlank()) {
            viewModelScope.launch {
                val result = repository.addExperience(uid, expGained = 30, episodeWatched = true)
                result.onSuccess { (newLevel, leveledUp) ->
                    if (leveledUp) {
                        val title = uiState.value.currentUserProfile?.calculateTitle() ?: "Pendekar Mahir"
                        _levelUpCelebration.value = Pair(newLevel, title)
                    }
                }
            }
        }
    }

    fun closePlayer() {
        _currentEpisode.value = null
    }

    fun toggleWatchlist(series: AnimeSeries) {
        val uid = _currentUserId.value
        if (uid.isBlank()) {
            _snackbarMessage.value = "Silakan login terlebih dahulu untuk menyimpan daftar tonton."
            return
        }
        viewModelScope.launch {
            repository.toggleWatchlist(uid, series)
                .onSuccess { added ->
                    _snackbarMessage.value = if (added) {
                        "${series.title} ditambahkan ke Daftar Tonton (+10 EXP)!"
                    } else {
                        "${series.title} dihapus dari Daftar Tonton."
                    }
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Gagal memperbarui daftar tonton."
                }
        }
    }

    fun saveProgress(positionMs: Long, durationMs: Long) {
        val uid = _currentUserId.value
        val series = _selectedSeries.value ?: return
        val ep = _currentEpisode.value ?: return
        if (uid.isNotBlank() && durationMs > 0) {
            viewModelScope.launch {
                repository.recordWatchProgress(
                    userId = uid,
                    animeId = series.id,
                    title = "${series.title} - ${ep.title}",
                    episodeNumber = ep.episodeNumber,
                    positionMs = positionMs,
                    durationMs = durationMs
                )
            }
        }
    }

    fun updateProfile(displayName: String, avatarId: String, bio: String, favoriteGenre: String) {
        val uid = _currentUserId.value
        if (uid.isBlank()) return
        viewModelScope.launch {
            repository.updateProfile(uid, displayName, avatarId, bio, favoriteGenre)
                .onSuccess {
                    _isEditProfileOpen.value = false
                    _snackbarMessage.value = "Profil berhasil diperbarui!"
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Gagal memperbarui profil."
                }
        }
    }

    fun openEditProfile(open: Boolean) {
        _isEditProfileOpen.value = open
    }

    fun submitReview(animeId: String, rating: Int, comment: String) {
        val uid = _currentUserId.value
        val profile = uiState.value.currentUserProfile
        if (uid.isBlank() || profile == null) {
            _snackbarMessage.value = "Silakan login untuk memberikan ulasan."
            return
        }
        viewModelScope.launch {
            repository.submitReview(animeId, profile, rating, comment)
                .onSuccess {
                    _snackbarMessage.value = "Ulasan berhasil dikirim (+15 EXP)!"
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Gagal mengirim ulasan."
                }
        }
    }

    fun claimDailyCheckIn() {
        val uid = _currentUserId.value
        if (uid.isBlank()) return
        viewModelScope.launch {
            repository.addExperience(uid, expGained = 25, episodeWatched = false)
                .onSuccess { (newLevel, leveledUp) ->
                    _snackbarMessage.value = "Check-in Harian Berhasil! +25 EXP!"
                    if (leveledUp) {
                        val title = uiState.value.currentUserProfile?.calculateTitle() ?: "Pendekar Mahir"
                        _levelUpCelebration.value = Pair(newLevel, title)
                    }
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Gagal check-in."
                }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategory(category: SeriesCategory) {
        _selectedCategory.value = category
    }

    fun dismissLevelUp() {
        _levelUpCelebration.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}

class AniDonghuaViewModelFactory(
    private val repository: FirestoreRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AniDonghuaViewModel(repository) as T
    }
}
