package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AnimeCatalog
import com.example.data.model.AnimeSeries
import com.example.data.model.SeriesCategory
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

@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: SeriesCategory,
    onCategorySelect: (SeriesCategory) -> Unit,
    onSeriesClick: (AnimeSeries) -> Unit,
    onWatchEpisode: (AnimeSeries) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredSeries = if (searchQuery.isNotBlank()) {
        AnimeCatalog.search(searchQuery)
    } else {
        AnimeCatalog.filterByCategory(selectedCategory)
    }

    val featuredSeries = AnimeCatalog.getSeriesById("btth") ?: AnimeCatalog.seriesList.first()
    val donghuaList = AnimeCatalog.filterByCategory(SeriesCategory.DONGHUA)
    val animeList = AnimeCatalog.filterByCategory(SeriesCategory.ANIME)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AniMidnightBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Search bar
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Cari anime atau donghua favoritmu...", color = AniTextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari", tint = AniCyanPrimary) },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Hapus", tint = AniTextMuted)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AniCyanPrimary,
                        unfocusedBorderColor = AniOutline,
                        focusedContainerColor = AniSurfaceDark,
                        unfocusedContainerColor = AniSurfaceDark,
                        focusedTextColor = AniTextPrimary,
                        unfocusedTextColor = AniTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_text_field")
                )
            }
        }

        // Category Filter Chips
        item {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeriesCategory.values()) { category ->
                    val isSelected = selectedCategory == category
                    FilterChip(
                        selected = isSelected,
                        onClick = { onCategorySelect(category) },
                        label = {
                            Text(
                                text = category.displayName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AniCyanPrimary,
                            selectedLabelColor = AniMidnightBg,
                            containerColor = AniSurfaceDark,
                            labelColor = AniTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = AniOutline,
                            selectedBorderColor = AniCyanPrimary
                        ),
                        modifier = Modifier.testTag("cat_chip_${category.name.lowercase()}")
                    )
                }
            }
        }

        // If not searching, show Featured Banner
        if (searchQuery.isBlank() && selectedCategory == SeriesCategory.ALL) {
            item {
                FeaturedHeroBanner(
                    series = featuredSeries,
                    onWatchClick = { onWatchEpisode(featuredSeries) },
                    onDetailsClick = { onSeriesClick(featuredSeries) }
                )
            }

            // Trending Donghua Section
            item {
                SectionHeader(title = "🐉 DONGHUA POPULER (SUB INDO)", onSeeAll = { onCategorySelect(SeriesCategory.DONGHUA) })
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(donghuaList) { item ->
                        SeriesPosterCard(
                            series = item,
                            onClick = { onSeriesClick(item) }
                        )
                    }
                }
            }

            // Trending Anime Section
            item {
                SectionHeader(title = "⚡ ANIME TERHANGAT (SUB INDO)", onSeeAll = { onCategorySelect(SeriesCategory.ANIME) })
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(animeList) { item ->
                        SeriesPosterCard(
                            series = item,
                            onClick = { onSeriesClick(item) }
                        )
                    }
                }
            }
        }

        // Main Grid / Filtered Results
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = if (searchQuery.isNotBlank()) "HASIL PENCARIAN (${filteredSeries.size})" else "SEMUA KATALOG ANIME & DONGHUA",
                    style = MaterialTheme.typography.titleSmall,
                    color = AniCyanPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Vertical List Items
        items(filteredSeries, key = { it.id }) { series ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SeriesHorizontalCard(
                    series = series,
                    onClick = { onSeriesClick(series) },
                    onPlay = { onWatchEpisode(series) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, onSeeAll: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = AniCyanPrimary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Lihat Semua",
            style = MaterialTheme.typography.labelSmall,
            color = AniTextMuted,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clickable { onSeeAll() }
        )
    }
}

@Composable
private fun FeaturedHeroBanner(
    series: AnimeSeries,
    onWatchClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(210.dp)
            .clickable { onDetailsClick() }
            .testTag("featured_hero_banner"),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, AniOutline)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_anidonghua_hero),
                contentDescription = series.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Gradient scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Transparent,
                                AniMidnightBg.copy(alpha = 0.5f),
                                AniMidnightBg.copy(alpha = 0.95f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(shape = RoundedCornerShape(4.dp), color = SubIndoGreen.copy(alpha = 0.9f)) {
                        Text(
                            text = "SUB INDO",
                            style = MaterialTheme.typography.labelSmall,
                            color = AniMidnightBg,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(4.dp), color = AniCyanPrimary.copy(alpha = 0.2f)) {
                        Text(
                            text = series.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = AniCyanPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = AniTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = "${series.genres.take(3).joinToString(" • ")} • ⭐ ${series.rating}",
                    style = MaterialTheme.typography.bodySmall,
                    color = AniTextSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = onWatchClick,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AniCyanPrimary, contentColor = AniMidnightBg),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tonton Sekarang", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SeriesPosterCard(
    series: AnimeSeries,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(135.dp)
            .clickable { onClick() }
            .testTag("series_card_${series.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AniSurfaceDark),
        border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.6f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
            ) {
                AsyncImage(
                    model = series.coverUrl,
                    contentDescription = series.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Sub Indo Badge on top right
                Surface(
                    shape = RoundedCornerShape(bottomStart = 8.dp),
                    color = SubIndoGreen,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "SUB INDO",
                        style = MaterialTheme.typography.labelSmall,
                        color = AniMidnightBg,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    )
                }

                // Rating overlay on bottom left
                Surface(
                    shape = RoundedCornerShape(topEnd = 8.dp),
                    color = Color.Black.copy(alpha = 0.75f),
                    modifier = Modifier.align(Alignment.BottomStart)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AniGold, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "${series.rating}", color = AniGoldGlow, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = series.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = AniTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    lineHeight = 16.sp
                )
                Text(
                    text = "${series.episodes.size} Episode",
                    style = MaterialTheme.typography.labelSmall,
                    color = AniTextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
fun SeriesHorizontalCard(
    series: AnimeSeries,
    onClick: () -> Unit,
    onPlay: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("series_item_${series.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = AniCardElevated),
        border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 110.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                AsyncImage(
                    model = series.coverUrl,
                    contentDescription = series.title,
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = AniCyanPrimary.copy(alpha = 0.15f)
                    ) {
                        Text(
                            text = series.category.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = AniCyanPrimary,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AniGold, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(text = "${series.rating}", color = AniGoldGlow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                Text(
                    text = series.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = AniTextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Text(
                    text = series.genres.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = AniTextSecondary,
                    maxLines = 1
                )

                Text(
                    text = "${series.episodes.size} Episode • ${series.status}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AniTextMuted
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = onPlay,
                modifier = Modifier
                    .size(40.dp)
                    .background(AniCyanPrimary, CircleShape)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Putar", tint = AniMidnightBg)
            }
        }
    }
}
