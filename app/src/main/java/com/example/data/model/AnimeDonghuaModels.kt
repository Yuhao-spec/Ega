package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class SeriesCategory(val displayName: String) {
    ALL("Semua"),
    DONGHUA("Donghua"),
    ANIME("Anime")
}

data class Episode(
    val id: String,
    val episodeNumber: Int,
    val title: String,
    val durationText: String,
    val videoUrl: String,
    val hasSubIndo: Boolean = true
)

data class AnimeSeries(
    val id: String,
    val title: String,
    val nativeTitle: String,
    val category: SeriesCategory,
    val synopsis: String,
    val coverUrl: String,
    val bannerUrl: String,
    val genres: List<String>,
    val rating: Float,
    val status: String,
    val studio: String,
    val releaseYear: Int,
    val episodes: List<Episode>,
    val hasSubIndo: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val email: String = "",
    val displayName: String = "Wibu Pengelana",
    val avatarId: String = "avatar_xiao_yan",
    val bio: String = "Pencinta kultivasi Donghua dan anime aksi nomor satu!",
    val favoriteGenre: String = "Kultivasi Xianxia",
    val level: Int = 1,
    val currentExp: Int = 0,
    val totalEpisodesWatched: Int = 0,
    val title: String = "Wibu Pemula",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun expForNextLevel(): Int = level * 100

    fun calculateTitle(): String = when {
        level >= 20 -> "Wibu Legendaris (Immortal Sovereign)"
        level >= 15 -> "Master Kultivasi Tingkat Tinggi"
        level >= 10 -> "Pendekar Donghua Sejati"
        level >= 5 -> "Penjelajah Anime Mahir"
        else -> "Wibu Pemula"
    }
}

@Keep
@IgnoreExtraProperties
data class WatchlistItem(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val title: String = "",
    val coverUrl: String = "",
    val category: String = "ANIME",
    @ServerTimestamp val addedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchHistoryItem(
    @DocumentId val id: String = "",
    val animeId: String = "",
    val title: String = "",
    val episodeNumber: Int = 1,
    val playbackPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    @ServerTimestamp val watchedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val animeId: String = "",
    val userName: String = "",
    val userAvatar: String = "avatar_jinwoo",
    val userLevel: Int = 1,
    val rating: Int = 5,
    val comment: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class AvatarPreset(
    val id: String,
    val name: String,
    val character: String,
    val origin: String,
    val emoji: String,
    val previewBgColor: Long
)

object AvatarCatalog {
    val presets = listOf(
        AvatarPreset("avatar_xiao_yan", "Xiao Yan", "Kaisar Api", "Battle Through The Heavens", "🔥", 0xFFFF5722),
        AvatarPreset("avatar_tang_san", "Tang San", "Raja Asura", "Soul Land (Douluo Dalu)", "🌊", 0xFF2196F3),
        AvatarPreset("avatar_shi_hao", "Shi Hao", "Kaisar Huang", "Perfect World", "⚡", 0xFFFFC107),
        AvatarPreset("avatar_jinwoo", "Sung Jin-Woo", "Shadow Monarch", "Solo Leveling", "🗡️", 0xFF9C27B0),
        AvatarPreset("avatar_frieren", "Frieren", "Penyihir Abadi", "Frieren", "🪄", 0xFF00BCD4),
        AvatarPreset("avatar_gojo", "Satoru Gojo", "Penyihir Terkuat", "Jujutsu Kaisen", "👁️", 0xFF3F51B5),
        AvatarPreset("avatar_tanjiro", "Tanjiro", "Pernapasan Matahari", "Demon Slayer", "⚔️", 0xFF4CAF50),
        AvatarPreset("avatar_luffy", "Monkey D. Luffy", "Raja Bajak Laut", "One Piece", "🍖", 0xFFE91E63)
    )

    fun getPreset(id: String): AvatarPreset =
        presets.firstOrNull { it.id == id } ?: presets.first()
}
