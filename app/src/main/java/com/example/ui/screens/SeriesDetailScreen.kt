package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.AnimeSeries
import com.example.data.model.Episode
import com.example.data.model.UserProfile
import com.example.data.model.UserReview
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
fun SeriesDetailScreen(
    series: AnimeSeries,
    isInWatchlist: Boolean,
    reviews: List<UserReview>,
    currentUserProfile: UserProfile?,
    onBack: () -> Unit,
    onPlayEpisode: (Episode) -> Unit,
    onToggleWatchlist: () -> Unit,
    onSubmitReview: (rating: Int, comment: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isReviewDialogOpen by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AniMidnightBg),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Backdrop Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                AsyncImage(
                    model = series.bannerUrl,
                    contentDescription = series.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.4f),
                                    Color.Transparent,
                                    AniMidnightBg
                                )
                            )
                        )
                )

                // Back Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(12.dp)
                        .size(42.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("detail_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }

                // Poster & Title Header overlay
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = series.coverUrl,
                        contentDescription = series.title,
                        modifier = Modifier
                            .size(width = 100.dp, height = 145.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.5.dp, AniCyanPrimary), RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(shape = RoundedCornerShape(4.dp), color = SubIndoGreen) {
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

                        Text(
                            text = series.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = AniTextPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2
                        )
                        Text(
                            text = series.nativeTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = AniTextMuted
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = AniGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(text = "${series.rating} / 10", color = AniGoldGlow, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = "Tahun ${series.releaseYear}", color = AniTextSecondary, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        // Action Buttons: Play Ep 1 & Toggle Watchlist
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { series.episodes.firstOrNull()?.let { onPlayEpisode(it) } },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AniCyanPrimary, contentColor = AniMidnightBg),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp)
                        .testTag("play_ep1_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Putar Episode 1", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onToggleWatchlist,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isInWatchlist) SubIndoGreen else AniOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = if (isInWatchlist) SubIndoGreen else AniTextSecondary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("watchlist_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isInWatchlist) "Tersimpan" else "+ Daftar",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Synopsis Section
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AniSurfaceDark),
                border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.5f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "SINOPSIS LENGKAP (SUB INDONESIA)",
                        style = MaterialTheme.typography.titleSmall,
                        color = AniCyanPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = series.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = AniTextSecondary,
                        lineHeight = 22.sp
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Studio: ${series.studio} • Status: ${series.status}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AniTextMuted
                    )
                }
            }
        }

        // Episode List Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "DAFTAR EPISODE (${series.episodes.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = AniCyanPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "HD 1080p Sub Indo",
                    style = MaterialTheme.typography.labelSmall,
                    color = SubIndoGreen
                )
            }
        }

        // Episodes items
        items(series.episodes, key = { it.id }) { ep ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayEpisode(ep) }
                        .testTag("episode_card_${ep.episodeNumber}"),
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
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(AniCyanPrimary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${ep.episodeNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = AniCyanPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column {
                                Text(
                                    text = ep.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = AniTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Durasi: ${ep.durationText} • Sub Indonesia",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = AniTextMuted
                                )
                            }
                        }

                        IconButton(
                            onClick = { onPlayEpisode(ep) },
                            modifier = Modifier
                                .size(36.dp)
                                .background(AniCyanPrimary, CircleShape)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Tonton", tint = AniMidnightBg)
                        }
                    }
                }
            }
        }

        // Community Reviews Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ULASAN KOMUNITAS (${reviews.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = AniCyanPrimary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedButton(
                    onClick = { isReviewDialogOpen = true },
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, AniGold),
                    modifier = Modifier.testTag("open_write_review_button")
                ) {
                    Text("⭐ Tulis Ulasan", style = MaterialTheme.typography.labelSmall, color = AniGoldGlow, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (reviews.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Belum ada ulasan untuk seri ini. Jadilah wibu pertama yang menulis ulasan dan raih +15 EXP!",
                        style = MaterialTheme.typography.bodySmall,
                        color = AniTextMuted
                    )
                }
            }
        } else {
            items(reviews, key = { it.id.ifBlank { "${it.userId}_${it.comment.hashCode()}" } }) { review ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = AniSurfaceDark),
                        border = BorderStroke(1.dp, AniOutline.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = review.userName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = AniTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = AniGold.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "Lv.${review.userLevel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AniGoldGlow,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }

                                Row {
                                    repeat(review.rating) {
                                        Icon(Icons.Default.Star, contentDescription = null, tint = AniGold, modifier = Modifier.size(13.dp))
                                    }
                                }
                            }

                            Text(
                                text = review.comment,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AniTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }

    // Write Review Dialog
    if (isReviewDialogOpen) {
        WriteReviewDialog(
            onDismiss = { isReviewDialogOpen = false },
            onSubmit = { rating, comment ->
                onSubmitReview(rating, comment)
                isReviewDialogOpen = false
            }
        )
    }
}

@Composable
private fun WriteReviewDialog(
    onDismiss: () -> Unit,
    onSubmit: (rating: Int, comment: String) -> Unit
) {
    var rating by remember { mutableFloatStateOf(5f) }
    var comment by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AniSurfaceDark,
        title = {
            Text(
                text = "Tulis Ulasan & Beri Rating",
                style = MaterialTheme.typography.titleLarge,
                color = AniCyanPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Rating: ${rating.toInt()} Bintang ", style = MaterialTheme.typography.titleMedium, color = AniGoldGlow)
                    repeat(rating.toInt()) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = AniGold, modifier = Modifier.size(18.dp))
                    }
                }
                Slider(
                    value = rating,
                    onValueChange = { rating = it },
                    valueRange = 1f..5f,
                    steps = 3,
                    colors = SliderDefaults.colors(thumbColor = AniGold, activeTrackColor = AniGold)
                )

                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Ulasanmu (misal: Animasi pertarungan sangat epik)") },
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AniCyanPrimary,
                        unfocusedBorderColor = AniOutline,
                        focusedTextColor = AniTextPrimary,
                        unfocusedTextColor = AniTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(rating.toInt(), comment) },
                enabled = comment.trim().length >= 3,
                colors = ButtonDefaults.buttonColors(containerColor = AniCyanPrimary, contentColor = AniMidnightBg),
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text("Kirim Ulasan (+15 EXP)", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = AniTextMuted)
            }
        }
    )
}
