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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AvatarCatalog
import com.example.data.model.UserProfile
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
fun ProfileScreen(
    userProfile: UserProfile?,
    onUpdateProfile: (displayName: String, avatarId: String, bio: String, favoriteGenre: String) -> Unit,
    onDailyCheckIn: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditingProfile by remember { mutableStateOf(false) }

    val profile = userProfile ?: UserProfile()
    val activeAvatar = AvatarCatalog.getPreset(profile.avatarId)
    val nextLevelExp = profile.expForNextLevel()
    val progress = (profile.currentExp.toFloat() / nextLevelExp).coerceIn(0f, 1f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AniMidnightBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Main User Card with Avatar and Title
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AniSurfaceDark),
                border = BorderStroke(1.dp, AniCyanPrimary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Avatar with glowing ring
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(Color(activeAvatar.previewBgColor).copy(alpha = 0.25f))
                            .border(BorderStroke(2.5.dp, AniCyanPrimary), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = activeAvatar.emoji, fontSize = 42.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = profile.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = AniTextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = AniGold.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, AniGold)
                        ) {
                            Text(
                                text = "Lv.${profile.level}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AniGoldGlow,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }

                        Text(
                            text = profile.title.ifBlank { profile.calculateTitle() },
                            style = MaterialTheme.typography.bodySmall,
                            color = AniCyanPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "\"${profile.bio}\"",
                        style = MaterialTheme.typography.bodySmall,
                        color = AniTextSecondary,
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Level EXP Progress Bar
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Progres EXP Menuju Lv.${profile.level + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = AniTextMuted
                            )
                            Text(
                                text = "${profile.currentExp} / $nextLevelExp EXP",
                                style = MaterialTheme.typography.labelSmall,
                                color = AniGoldGlow,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFF0F1420))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(progress)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(AniCyanPrimary, AniGold)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Edit Profile Button
                    Button(
                        onClick = { isEditingProfile = true },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AniCardElevated, contentColor = AniTextPrimary),
                        border = BorderStroke(1.dp, AniOutline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .testTag("open_edit_profile_button")
                    ) {
                        Text("✏️ Edit Profil & Ganti Avatar", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Daily Check-In EXP Booster Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AniCardElevated),
                border = BorderStroke(1.dp, AniGold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "🎁", fontSize = 28.sp)
                        Column {
                            Text(
                                text = "Check-in Harian Wibu",
                                style = MaterialTheme.typography.titleSmall,
                                color = AniGoldGlow,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Klaim +25 EXP gratis setiap hari!",
                                style = MaterialTheme.typography.bodySmall,
                                color = AniTextSecondary
                            )
                        }
                    }

                    Button(
                        onClick = onDailyCheckIn,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AniGold, contentColor = AniMidnightBg),
                        modifier = Modifier.testTag("daily_checkin_button")
                    ) {
                        Text("Klaim", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Wibu Level Milestones Guide
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = AniSurfaceDark),
                border = BorderStroke(1.dp, AniOutline)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🏆 TINGKATAN GELAR & LEVEL WIBU",
                        style = MaterialTheme.typography.titleSmall,
                        color = AniCyanPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    MilestoneRow(levelRange = "Lv. 1 - 4", title = "Wibu Pemula", desc = "Memulai petualangan anime & donghua", isCurrent = profile.level in 1..4)
                    MilestoneRow(levelRange = "Lv. 5 - 9", title = "Penjelajah Anime", desc = "Menonton lebih dari 10 episode", isCurrent = profile.level in 5..9)
                    MilestoneRow(levelRange = "Lv. 10 - 14", title = "Pendekar Donghua Sejati", desc = "Kultivator animasi Tiongkok tangguh", isCurrent = profile.level in 10..14)
                    MilestoneRow(levelRange = "Lv. 15 - 19", title = "Master Kultivasi Mahadewa", desc = "Penikmat donghua & anime tingkat tinggi", isCurrent = profile.level in 15..19)
                    MilestoneRow(levelRange = "Lv. 20+", title = "Wibu Legendaris (Immortal)", desc = "Gelar tertinggi penguasa semesta animasi", isCurrent = profile.level >= 20)
                }
            }
        }

        // Sign Out Button
        item {
            OutlinedButton(
                onClick = onSignOut,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("profile_sign_out_button")
            ) {
                Text(
                    text = "Keluar Akun Google",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    // Edit Profile Dialog
    if (isEditingProfile) {
        EditProfileDialog(
            currentProfile = profile,
            onDismiss = { isEditingProfile = false },
            onSave = { name, avatarId, bio, genre ->
                onUpdateProfile(name, avatarId, bio, genre)
                isEditingProfile = false
            }
        )
    }
}

@Composable
private fun MilestoneRow(levelRange: String, title: String, desc: String, isCurrent: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isCurrent) AniCyanPrimary.copy(alpha = 0.15f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = levelRange, style = MaterialTheme.typography.labelSmall, color = if (isCurrent) AniGoldGlow else AniTextMuted, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = title, style = MaterialTheme.typography.titleSmall, color = if (isCurrent) AniCyanPrimary else AniTextPrimary, fontWeight = FontWeight.Bold)
            }
            Text(text = desc, style = MaterialTheme.typography.bodySmall, color = AniTextSecondary)
        }
        if (isCurrent) {
            Surface(shape = RoundedCornerShape(4.dp), color = AniCyanPrimary) {
                Text(text = "Aktif", style = MaterialTheme.typography.labelSmall, color = AniMidnightBg, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
private fun EditProfileDialog(
    currentProfile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, avatarId: String, bio: String, favoriteGenre: String) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.displayName) }
    var selectedAvatarId by remember { mutableStateOf(currentProfile.avatarId) }
    var bio by remember { mutableStateOf(currentProfile.bio) }
    var favoriteGenre by remember { mutableStateOf(currentProfile.favoriteGenre) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AniSurfaceDark,
        title = {
            Text(
                text = "Edit Profil Pengguna",
                style = MaterialTheme.typography.titleLarge,
                color = AniCyanPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Avatar Picker
                Text(
                    text = "Pilih Avatar Karakter:",
                    style = MaterialTheme.typography.labelMedium,
                    color = AniTextSecondary,
                    fontWeight = FontWeight.Bold
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(AvatarCatalog.presets) { preset ->
                        val isSelected = selectedAvatarId == preset.id
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color(preset.previewBgColor).copy(alpha = 0.25f))
                                .border(
                                    BorderStroke(
                                        if (isSelected) 2.5.dp else 1.dp,
                                        if (isSelected) AniCyanPrimary else AniOutline
                                    ),
                                    CircleShape
                                )
                                .clickable { selectedAvatarId = preset.id },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = preset.emoji, fontSize = 26.sp)
                        }
                    }
                }

                // Name Input
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Panggilan") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AniCyanPrimary,
                        unfocusedBorderColor = AniOutline,
                        focusedTextColor = AniTextPrimary,
                        unfocusedTextColor = AniTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_name_input")
                )

                // Bio Input
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Bio / Kata Favorit") },
                    maxLines = 3,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AniCyanPrimary,
                        unfocusedBorderColor = AniOutline,
                        focusedTextColor = AniTextPrimary,
                        unfocusedTextColor = AniTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_bio_input")
                )

                // Favorite Genre Input
                OutlinedTextField(
                    value = favoriteGenre,
                    onValueChange = { favoriteGenre = it },
                    label = { Text("Genre Favorit (misal: Donghua Xianxia)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AniCyanPrimary,
                        unfocusedBorderColor = AniOutline,
                        focusedTextColor = AniTextPrimary,
                        unfocusedTextColor = AniTextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("edit_genre_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedAvatarId, bio, favoriteGenre) },
                colors = ButtonDefaults.buttonColors(containerColor = AniCyanPrimary, contentColor = AniMidnightBg),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = AniTextMuted)
            }
        }
    )
}
