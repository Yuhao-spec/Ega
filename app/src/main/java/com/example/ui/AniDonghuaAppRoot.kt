package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import com.example.data.model.UserProfile
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AnimeCatalog
import com.example.data.model.AvatarCatalog
import com.example.data.model.SeriesCategory
import com.example.data.repository.FirestoreRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.attemptAutoSignIn
import com.example.ui.auth.signOut
import com.example.ui.player.ExoVideoPlayer
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SeriesDetailScreen
import com.example.ui.theme.AniCardElevated
import com.example.ui.theme.AniCyanPrimary
import com.example.ui.theme.AniGold
import com.example.ui.theme.AniGoldGlow
import com.example.ui.theme.AniMidnightBg
import com.example.ui.theme.AniOutline
import com.example.ui.theme.AniSurfaceDark
import com.example.ui.theme.AniTextMuted
import com.example.ui.theme.AniTextPrimary
import com.example.ui.theme.AniTextSecondary
import com.example.ui.theme.SubIndoGreen
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class AniTab(
    val title: String,
    val icon: ImageVector,
    val testTag: String
) {
    HOME("Beranda", Icons.Default.Home, "tab_home"),
    DONGHUA("Donghua", Icons.Default.Tv, "tab_donghua"),
    ANIME("Anime", Icons.Default.Movie, "tab_anime"),
    LIBRARY("Koleksi", Icons.Default.Bookmark, "tab_library"),
    PROFILE("Profil", Icons.Default.Person, "tab_profile")
}

@Composable
fun AniDonghuaAppRoot(
    repository: FirestoreRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(false) }

    // Observe Firebase Auth state
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Attempt silent auto sign in once on startup
    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = { /* user will see welcome or continue as guest */ },
            scope = scope
        )
    }

    if (currentUser == null && !isGuestMode) {
        AuthScreen(
            onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
            },
            onContinueGuest = {
                isGuestMode = true
            },
            modifier = modifier
        )
        return
    }

    // Authenticated / Main app flow
    val viewModel: AniDonghuaViewModel = viewModel(
        factory = AniDonghuaViewModelFactory(repository)
    )

    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            viewModel.onUserAuthenticated(user.uid, user.email ?: "", user.displayName ?: "Wibu Pengelana")
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var currentTab by remember { mutableStateOf(AniTab.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    // Handle back button for video player and detail view
    BackHandler(enabled = uiState.currentPlayingEpisode != null || uiState.selectedSeries != null) {
        if (uiState.currentPlayingEpisode != null) {
            viewModel.closePlayer()
        } else if (uiState.selectedSeries != null) {
            viewModel.selectSeries(null)
        }
    }

    // Full Screen Video Player View
    val playingEpisode = uiState.currentPlayingEpisode
    val selectedSeries = uiState.selectedSeries
    if (playingEpisode != null && selectedSeries != null) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(AniMidnightBg)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Player Top Back Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.closePlayer() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tutup Pemutar",
                        tint = Color.White
                    )
                }
                Text(
                    text = "${selectedSeries.title} — ${playingEpisode.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }

            ExoVideoPlayer(
                videoUrl = playingEpisode.videoUrl,
                title = selectedSeries.title,
                episodeText = "Episode ${playingEpisode.episodeNumber}: ${playingEpisode.title}",
                onProgressUpdate = { pos, dur ->
                    viewModel.saveProgress(pos, dur)
                },
                onCompleted = {
                    viewModel.closePlayer()
                },
                modifier = Modifier.fillMaxWidth()
            )

            // Episode Selector list below video
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PILIH EPISODE LAIN:",
                        style = MaterialTheme.typography.labelMedium,
                        color = AniCyanPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(shape = RoundedCornerShape(4.dp), color = SubIndoGreen) {
                        Text(
                            text = "SUB INDO AKTIF",
                            style = MaterialTheme.typography.labelSmall,
                            color = AniMidnightBg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                selectedSeries.episodes.forEach { ep ->
                    val isCurrent = ep.id == playingEpisode.id
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { viewModel.playEpisode(selectedSeries, ep) },
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) AniCyanPrimary.copy(alpha = 0.2f) else AniCardElevated
                        ),
                        border = BorderStroke(1.dp, if (isCurrent) AniCyanPrimary else AniOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Episode ${ep.episodeNumber}: ${ep.title}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCurrent) AniCyanPrimary else AniTextPrimary,
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = ep.durationText,
                                style = MaterialTheme.typography.labelSmall,
                                color = AniTextMuted
                            )
                        }
                    }
                }
            }
        }
        return
    }

    // Detail Screen
    if (selectedSeries != null) {
        SeriesDetailScreen(
            series = selectedSeries,
            isInWatchlist = uiState.watchlist.any { it.animeId == selectedSeries.id },
            reviews = uiState.reviews,
            currentUserProfile = uiState.currentUserProfile,
            onBack = { viewModel.selectSeries(null) },
            onPlayEpisode = { ep -> viewModel.playEpisode(selectedSeries, ep) },
            onToggleWatchlist = { viewModel.toggleWatchlist(selectedSeries) },
            onSubmitReview = { rating, comment -> viewModel.submitReview(selectedSeries.id, rating, comment) },
            modifier = modifier
        )
        return
    }

    // Main App Scaffold with Top Bar and Bottom Navigation
    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(AniMidnightBg),
        containerColor = AniMidnightBg,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            TopAppBarHeader(
                profile = uiState.currentUserProfile,
                onProfileClick = { currentTab = AniTab.PROFILE }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = AniSurfaceDark,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                tonalElevation = 8.dp
            ) {
                AniTab.values().forEach { tab ->
                    val selected = currentTab == tab
                    NavigationBarItem(
                        selected = selected,
                        onClick = { currentTab = tab },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = if (selected) AniMidnightBg else AniTextMuted
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) AniCyanPrimary else AniTextMuted
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            indicatorColor = AniCyanPrimary,
                            selectedIconColor = AniMidnightBg,
                            unselectedIconColor = AniTextMuted,
                            selectedTextColor = AniCyanPrimary,
                            unselectedTextColor = AniTextMuted
                        ),
                        modifier = Modifier.testTag(tab.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Crossfade(targetState = currentTab, label = "tab_fade") { tab ->
                when (tab) {
                    AniTab.HOME -> {
                        HomeScreen(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            selectedCategory = uiState.selectedCategory,
                            onCategorySelect = { viewModel.setCategory(it) },
                            onSeriesClick = { series -> viewModel.selectSeries(series) },
                            onWatchEpisode = { series ->
                                series.episodes.firstOrNull()?.let { ep ->
                                    viewModel.playEpisode(series, ep)
                                }
                            }
                        )
                    }
                    AniTab.DONGHUA -> {
                        HomeScreen(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            selectedCategory = SeriesCategory.DONGHUA,
                            onCategorySelect = { viewModel.setCategory(it) },
                            onSeriesClick = { series -> viewModel.selectSeries(series) },
                            onWatchEpisode = { series ->
                                series.episodes.firstOrNull()?.let { ep ->
                                    viewModel.playEpisode(series, ep)
                                }
                            }
                        )
                    }
                    AniTab.ANIME -> {
                        HomeScreen(
                            searchQuery = uiState.searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            selectedCategory = SeriesCategory.ANIME,
                            onCategorySelect = { viewModel.setCategory(it) },
                            onSeriesClick = { series -> viewModel.selectSeries(series) },
                            onWatchEpisode = { series ->
                                series.episodes.firstOrNull()?.let { ep ->
                                    viewModel.playEpisode(series, ep)
                                }
                            }
                        )
                    }
                    AniTab.LIBRARY -> {
                        LibraryScreen(
                            watchlist = uiState.watchlist,
                            watchHistory = uiState.watchHistory,
                            onSeriesClick = { series -> viewModel.selectSeries(series) },
                            onWatchHistoryItemClick = { historyItem ->
                                val series = AnimeCatalog.getSeriesById(historyItem.animeId)
                                if (series != null) {
                                    val ep = series.episodes.firstOrNull { it.episodeNumber == historyItem.episodeNumber } ?: series.episodes.first()
                                    viewModel.playEpisode(series, ep)
                                }
                            }
                        )
                    }
                    AniTab.PROFILE -> {
                        ProfileScreen(
                            userProfile = uiState.currentUserProfile,
                            onUpdateProfile = { name, avatar, bio, genre ->
                                viewModel.updateProfile(name, avatar, bio, genre)
                            },
                            onDailyCheckIn = { viewModel.claimDailyCheckIn() },
                            onSignOut = {
                                signOut(credentialManager, scope) {
                                    currentUser = null
                                    isGuestMode = false
                                }
                            }
                        )
                    }
                }
            }

            // Level Up Celebration Dialog
            uiState.levelUpCelebration?.let { (level, title) ->
                LevelUpDialog(
                    newLevel = level,
                    newTitle = title,
                    onDismiss = { viewModel.dismissLevelUp() }
                )
            }
        }
    }
}

@Composable
private fun TopAppBarHeader(
    profile: UserProfile?,
    onProfileClick: () -> Unit
) {
    val avatar = AvatarCatalog.getPreset(profile?.avatarId ?: "avatar_xiao_yan")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = AniSurfaceDark,
        border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🐉", fontSize = 24.sp)
                Column {
                    Text(
                        text = "ANIDONGHUA",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = AniCyanPrimary
                    )
                    Text(
                        text = "Anime & Donghua Sub Indo",
                        style = MaterialTheme.typography.labelSmall,
                        color = AniTextMuted,
                        fontSize = 10.sp
                    )
                }
            }

            // User Level Pill & Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onProfileClick() }
                    .padding(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AniGold.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AniGold)
                ) {
                    Text(
                        text = "Lv.${profile?.level ?: 1}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = AniGoldGlow,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(avatar.previewBgColor).copy(alpha = 0.3f))
                        .border(1.5.dp, AniCyanPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = avatar.emoji, fontSize = 18.sp)
                }
            }
        }
    }
}

@Composable
private fun LevelUpDialog(
    newLevel: Int,
    newTitle: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AniSurfaceDark,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(text = "🎉", fontSize = 48.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "SELAMAT! LEVEL KAMU NAIK!",
                    style = MaterialTheme.typography.titleLarge,
                    color = AniGoldGlow,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Kamu kini mencapai Level $newLevel!",
                    style = MaterialTheme.typography.titleMedium,
                    color = AniTextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = AniCyanPrimary.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AniCyanPrimary)
                ) {
                    Text(
                        text = "Gelar Baru: $newTitle",
                        style = MaterialTheme.typography.bodyMedium,
                        color = AniCyanPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "Terus tonton anime dan donghua favoritmu untuk mencapai tingkatan wibu tertinggi!",
                    style = MaterialTheme.typography.bodySmall,
                    color = AniTextSecondary
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = AniCyanPrimary, contentColor = AniMidnightBg),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Lanjutkan Nonton", fontWeight = FontWeight.Bold)
            }
        }
    )
}
