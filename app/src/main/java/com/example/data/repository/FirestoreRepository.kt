package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.R
import com.example.data.model.AnimeSeries
import com.example.data.model.UserProfile
import com.example.data.model.UserReview
import com.example.data.model.WatchHistoryItem
import com.example.data.model.WatchlistItem
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

enum class OperationType {
    CREATE, READ, UPDATE, DELETE, LIST, GET, WRITE
}

fun handleFirestoreError(exception: Exception, operationType: OperationType, path: String) {
    val errorDetails = mapOf(
        "operation" to operationType.name,
        "path" to path,
        "message" to (exception.localizedMessage ?: exception.message ?: "Unknown error"),
        "code" to ((exception as? FirebaseFirestoreException)?.code?.name ?: "UNKNOWN")
    )
    Log.e("FirestoreError", "Firestore error occurred: $errorDetails", exception)
}

class FirestoreRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus masuk dengan akun Google terlebih dahulu.")
    }

    // --- USER PROFILE & LEVELING ---

    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        if (userId.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun getOrCreateUserProfile(userId: String, email: String, defaultName: String): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)!!
                Result.success(existing)
            } else {
                val newProfile = UserProfile(
                    userId = userId,
                    email = email,
                    displayName = defaultName.ifBlank { "Wibu Pengelana" },
                    avatarId = "avatar_xiao_yan",
                    bio = "Pencinta kultivasi Donghua dan anime aksi nomor satu!",
                    favoriteGenre = "Kultivasi Xianxia",
                    level = 1,
                    currentExp = 0,
                    totalEpisodesWatched = 0,
                    title = "Wibu Pemula"
                )
                val payload = mapOf(
                    "userId" to userId,
                    "email" to email,
                    "displayName" to newProfile.displayName,
                    "avatarId" to newProfile.avatarId,
                    "bio" to newProfile.bio,
                    "favoriteGenre" to newProfile.favoriteGenre,
                    "level" to 1,
                    "currentExp" to 0,
                    "totalEpisodesWatched" to 0,
                    "title" to "Wibu Pemula",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(newProfile)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        avatarId: String,
        bio: String,
        favoriteGenre: String
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Tidak memiliki akses untuk mengubah profil pengguna lain." }
            require(displayName.isNotBlank() && displayName.length in 2..50) { "Nama tampilan harus 2 - 50 karakter." }

            val docRef = db.collection("users").document(userId)
            docRef.update(
                mapOf(
                    "displayName" to displayName.trim(),
                    "avatarId" to avatarId,
                    "bio" to bio.trim(),
                    "favoriteGenre" to favoriteGenre.trim(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addExperience(userId: String, expGained: Int, episodeWatched: Boolean): Result<Pair<Int, Boolean>> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Unauthorized" }

            val docRef = db.collection("users").document(userId)
            val snapshot = docRef.get().await()
            val currentProfile = snapshot.toObject(UserProfile::class.java) ?: UserProfile(userId = userId)

            var newExp = currentProfile.currentExp + expGained
            var newLevel = currentProfile.level
            var leveledUp = false

            var expNeeded = newLevel * 100
            while (newExp >= expNeeded) {
                newExp -= expNeeded
                newLevel += 1
                leveledUp = true
                expNeeded = newLevel * 100
            }

            val newTitle = when {
                newLevel >= 20 -> "Wibu Legendaris (Immortal Sovereign)"
                newLevel >= 15 -> "Master Kultivasi Tingkat Tinggi"
                newLevel >= 10 -> "Pendekar Donghua Sejati"
                newLevel >= 5 -> "Penjelajah Anime Mahir"
                else -> "Wibu Pemula"
            }

            val updates = mutableMapOf<String, Any>(
                "currentExp" to newExp,
                "level" to newLevel,
                "title" to newTitle,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (episodeWatched) {
                updates["totalEpisodesWatched"] = currentProfile.totalEpisodesWatched + 1
            }

            docRef.update(updates).await()
            Result.success(Pair(newLevel, leveledUp))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- WATCHLIST ---

    fun observeWatchlist(userId: String): Flow<List<WatchlistItem>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/watchlist"
        emitAll(
            db.collection("users").document(userId).collection("watchlist")
                .orderBy("addedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(WatchlistItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun toggleWatchlist(userId: String, series: AnimeSeries): Result<Boolean> {
        val path = "users/$userId/watchlist/${series.id}"
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Unauthorized" }

            val docRef = db.collection("users").document(userId).collection("watchlist").document(series.id)
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.delete().await()
                Result.success(false) // Removed
            } else {
                val payload = mapOf(
                    "animeId" to series.id,
                    "title" to series.title,
                    "coverUrl" to series.coverUrl,
                    "category" to series.category.name,
                    "addedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                // Award EXP for adding to watchlist
                addExperience(userId, expGained = 10, episodeWatched = false)
                Result.success(true) // Added
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- WATCH HISTORY ---

    fun observeWatchHistory(userId: String): Flow<List<WatchHistoryItem>> = flow {
        if (userId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users/$userId/history"
        emitAll(
            db.collection("users").document(userId).collection("history")
                .orderBy("watchedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(WatchHistoryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exToLog = firestoreError ?: (error as? Exception)
                    if (exToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordWatchProgress(
        userId: String,
        animeId: String,
        title: String,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long
    ): Result<Unit> {
        val path = "users/$userId/history/$animeId"
        return try {
            val uid = requireUserId()
            require(uid == userId) { "Unauthorized" }

            val docRef = db.collection("users").document(userId).collection("history").document(animeId)
            val payload = mapOf(
                "animeId" to animeId,
                "title" to title,
                "episodeNumber" to episodeNumber,
                "playbackPositionMs" to positionMs,
                "durationMs" to durationMs,
                "watchedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- REVIEWS & RATINGS ---

    fun observeReviews(animeId: String): Flow<List<UserReview>> = flow {
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("animeId", animeId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(UserReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    handleFirestoreError(firestoreError ?: (error as Exception), OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun submitReview(
        animeId: String,
        user: UserProfile,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val path = "reviews"
        return try {
            val uid = requireUserId()
            require(comment.trim().length in 3..500) { "Komentar ulasan harus 3 - 500 karakter." }
            require(rating in 1..5) { "Rating bintang harus bernilai 1 sampai 5." }

            val docRef = db.collection("reviews").document()
            val payload = mapOf(
                "userId" to uid,
                "animeId" to animeId,
                "userName" to user.displayName,
                "userAvatar" to user.avatarId,
                "userLevel" to user.level,
                "rating" to rating,
                "comment" to comment.trim(),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            // Award EXP for community engagement
            addExperience(uid, expGained = 15, episodeWatched = false)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
