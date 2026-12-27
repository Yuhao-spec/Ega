package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AnimeCatalog
import com.example.data.model.AnimeSeries
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.example.ui.theme.AniCardElevated
import com.example.ui.theme.AniCyanPrimary
import com.example.ui.theme.AniMidnightBg
import com.example.ui.theme.AniOutline
import com.example.ui.theme.AniSurfaceDark
import com.example.ui.theme.AniTextMuted
import com.example.ui.theme.AniTextPrimary
import com.example.ui.theme.AniTextSecondary
import com.example.ui.theme.SubIndoGreen

@Composable
fun LibraryScreen(
    watchlist: List<WatchlistItem>,
    watchHistory: List<WatchHistoryItem>,
    onSeriesClick: (AnimeSeries) -> Unit,
    onWatchHistoryItemClick: (WatchHistoryItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Daftar Tonton (${watchlist.size})", "Riwayat (${watchHistory.size})")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AniMidnightBg)
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = AniSurfaceDark,
            contentColor = AniCyanPrimary,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = AniCyanPrimary
                )
            }
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == index) AniCyanPrimary else AniTextMuted
                        )
                    },
                    modifier = Modifier.testTag("library_tab_$index")
                )
            }
        }

        if (selectedTab == 0) {
            // Watchlist Tab
            if (watchlist.isEmpty()) {
                EmptyLibraryView(
                    icon = "📌",
                    title = "Daftar Tonton Masih Kosong",
                    subtitle = "Simpan anime dan donghua favoritmu agar mudah diputar kembali kapan saja."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(watchlist, key = { it.id.ifBlank { it.animeId } }) { item ->
                        val series = AnimeCatalog.getSeriesById(item.animeId)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { series?.let { onSeriesClick(it) } }
                                .testTag("watchlist_item_${item.animeId}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AniCardElevated),
                            border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 65.dp, height = 90.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                ) {
                                    AsyncImage(
                                        model = item.coverUrl,
                                        contentDescription = item.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(bottomStart = 6.dp),
                                        color = SubIndoGreen,
                                        modifier = Modifier.align(Alignment.TopEnd)
                                    ) {
                                        Text(
                                            text = "SUB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AniMidnightBg,
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = AniCyanPrimary.copy(alpha = 0.15f)
                                    ) {
                                        Text(
                                            text = item.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AniCyanPrimary,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AniTextPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2
                                    )
                                }

                                IconButton(
                                    onClick = { series?.let { onSeriesClick(it) } },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(AniCyanPrimary, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Tonton", tint = AniMidnightBg)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Watch History Tab
            if (watchHistory.isEmpty()) {
                EmptyLibraryView(
                    icon = "📺",
                    title = "Belum Ada Riwayat Tontonan",
                    subtitle = "Mulai tonton episode anime atau donghua untuk mencatat progres tontonanmu."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(watchHistory, key = { it.id.ifBlank { it.animeId } }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onWatchHistoryItemClick(item) }
                                .testTag("history_item_${item.animeId}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = AniCardElevated),
                            border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AniTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Terakhir diputar: Episode ${item.episodeNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AniCyanPrimary
                                    )
                                }

                                IconButton(
                                    onClick = { onWatchHistoryItemClick(item) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(AniCyanPrimary, RoundedCornerShape(8.dp))
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Lanjutkan", tint = AniMidnightBg)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryView(icon: String, title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = icon, fontSize = 48.sp)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AniTextPrimary,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = AniTextSecondary
        )
    }
}
