package com.anivers.anime.data.repository

import android.content.Context
import com.anivers.anime.data.local.AppDatabase
import com.anivers.anime.data.local.BookmarkEntity
import com.anivers.anime.data.local.ProgressEntity
import com.anivers.anime.data.local.UnlockedAnimeEntity
import com.anivers.anime.utils.Constants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore is the source of truth for every user activity.
 *
 * Every network write is wrapped: a denied rule, offline device or malformed
 * document id must degrade to a safe value instead of throwing into a
 * coroutine (which used to crash the app while watching/bookmarking).
 */
class FirestoreRepository(private val context: Context) {
    private val db = AppDatabase.get(context)
    private val firestore get() = FirebaseFirestore.getInstance()
    private val auth get() = FirebaseAuth.getInstance()
    private val uid get() = auth.currentUser?.uid

    private suspend fun <T> safe(default: T, block: suspend () -> T): T = try {
        block()
    } catch (_: Exception) {
        default
    }

    private fun safeDocId(raw: String): String =
        raw.trim().replace('/', '_').replace('\\', '_').take(280).ifEmpty { "unknown" }

    private fun cleanText(raw: String, max: Int = 300): String =
        raw.trim().replace(Regex("[\\u0000-\\u001F]"), "").take(max)

    fun isAdmin(): Boolean =
        auth.currentUser?.email?.equals(Constants.ADMIN_EMAIL, ignoreCase = true) == true

    /** Create/refresh users/{uid} including the server-verifiable role. */
    suspend fun syncUserProfile() {
        val u = uid ?: return
        val user = auth.currentUser ?: return
        safe(Unit) {
            firestore.collection("users").document(u).set(
                mapOf(
                    "uid" to u,
                    "email" to (user.email ?: ""),
                    "displayName" to (user.displayName ?: ""),
                    "photoUrl" to (user.photoUrl?.toString() ?: ""),
                    "role" to if (isAdmin()) "admin" else "user",
                    "lastLoginAt" to FieldValue.serverTimestamp()
                ), SetOptions.merge()
            ).await()
            Unit
        }
    }

    // ---- ACTIVITY LOG (all anime-related actions) ----

    suspend fun logActivity(type: String, animeId: String = "", title: String = "", extra: String = ""): Boolean {
        val u = uid ?: return false
        val allowed = setOf(
            "detail_open", "bookmark_add", "bookmark_remove", "episode_start",
            "search", "genre_open", "key_earned", "unlock", "premium_purchase"
        )
        val event = if (type in allowed) type else "other"
        return safe(false) {
            firestore.collection("users").document(u).collection("activities").document().set(
                mapOf(
                    "type" to event,
                    "animeId" to cleanText(animeId, 300),
                    "title" to cleanText(title, 300),
                    "extra" to cleanText(extra, 120),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            true
        }
    }

    suspend fun recordHistory(
        seriesUrl: String,
        episode: String,
        title: String,
        cover: String,
        position: Long = 0L,
        duration: Long = 0L,
        completed: Boolean = false
    ): Boolean {
        val u = uid ?: return false
        if (seriesUrl.isBlank()) return false
        val id = safeDocId("${seriesUrl}_${episode}")
        return safe(false) {
            firestore.collection("users").document(u).collection("history").document(id).set(
                mapOf(
                    "animeId" to cleanText(seriesUrl),
                    "episodeId" to cleanText(episode.ifEmpty { seriesUrl }),
                    "episodeNumber" to cleanText(episode, 120),
                    "title" to cleanText(title.ifBlank { seriesUrl }),
                    "poster" to cover,
                    "position" to position,
                    "duration" to duration,
                    "completed" to completed,
                    "watchedAt" to FieldValue.serverTimestamp()
                ), SetOptions.merge()
            ).await()
            true
        }
    }

    fun historyFlow(): Flow<List<ProgressEntity>> = callbackFlow {
        val u = uid
        if (u == null) { trySend(emptyList()); close(); return@callbackFlow }
        val reg = firestore.collection("users").document(u).collection("history")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        val seriesUrl = (data["animeId"] ?: "").toString()
                        val episode = (data["episodeId"] ?: "").toString()
                        if (seriesUrl.isBlank()) return@mapNotNull null
                        ProgressEntity(
                            key = "$seriesUrl|$episode",
                            seriesUrl = seriesUrl,
                            episode = episode,
                            currentTime = (data["position"] as? Number)?.toLong() ?: 0L,
                            duration = (data["duration"] as? Number)?.toLong() ?: 0L,
                            progress = 0,
                            updatedAt = (data["watchedAt"] as? com.google.firebase.Timestamp)?.toDate()?.time ?: System.currentTimeMillis(),
                            judul = (data["title"] ?: seriesUrl).toString(),
                            cover = (data["poster"] ?: "").toString()
                        )
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    // ---- BOOKMARKS ----

    fun bookmarksFlow(): Flow<List<BookmarkEntity>> = callbackFlow {
        val u = uid
        if (u == null) { trySend(emptyList()); close(); return@callbackFlow }
        val reg = firestore.collection("users").document(u).collection("bookmarks")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        val id = (data["animeId"] ?: data["id"] ?: doc.id).toString()
                        val url = (data["url"] ?: id).toString()
                        val judul = (data["title"] ?: data["judul"] ?: "").toString()
                        val cover = (data["poster"] ?: data["cover"] ?: "").toString()
                        BookmarkEntity(id = id, url = url, judul = judul, cover = cover)
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun toggleBookmark(id: String, url: String, judul: String, cover: String, status: String = "", type: String = ""): Boolean {
        val u = uid ?: return false
        val animeId = safeDocId(id.ifEmpty { url })
        val docRef = firestore.collection("users").document(u).collection("bookmarks").document(animeId)
        val exists = safe(false) { docRef.get().await().exists() }
        val result = if (exists) {
            val ok = safe(false) { docRef.delete().await(); true }
            if (ok) { try { db.bookmarkDao().deleteById(id) } catch (_: Exception) {} }
            if (ok) logActivity("bookmark_remove", animeId, judul)
            false
        } else {
            val ok = safe(false) {
                docRef.set(
                    mapOf(
                        "animeId" to animeId, "title" to cleanText(judul), "poster" to cover,
                        "status" to cleanText(status, 120), "type" to cleanText(type, 120),
                        "url" to cleanText(url, 500), "judul" to cleanText(judul), "cover" to cover,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                true
            }
            if (ok) {
                try { db.bookmarkDao().insert(BookmarkEntity(id = id, url = url, judul = judul, cover = cover)) } catch (_: Exception) {}
                syncUserProfile()
                logActivity("bookmark_add", animeId, judul)
            }
            ok
        }
        return result
    }

    suspend fun removeBookmark(id: String) {
        val u = uid ?: return
        safe(Unit) {
            firestore.collection("users").document(u).collection("bookmarks").document(safeDocId(id)).delete().await()
            Unit
        }
        try { db.bookmarkDao().deleteById(id) } catch (_: Exception) {}
    }

    suspend fun isBookmarked(id: String, url: String): Boolean {
        val u = uid ?: return false
        val result = safe(false) {
            firestore.collection("users").document(u).collection("bookmarks")
                .document(safeDocId(id.ifEmpty { url })).get().await().exists()
        }
        return if (result) true else try {
            db.bookmarkDao().exists(id) || db.bookmarkDao().existsByUrl(url)
        } catch (_: Exception) { false }
    }

    suspend fun clearAllBookmarks() {
        val u = uid ?: return
        safe(Unit) {
            val snap = firestore.collection("users").document(u).collection("bookmarks").get().await()
            for (doc in snap.documents) safe(Unit) { doc.reference.delete().await(); Unit }
        }
        try { db.bookmarkDao().clearAll() } catch (_: Exception) {}
    }

    // ---- WATCH PROGRESS ----

    fun watchProgressFlow(): Flow<List<ProgressEntity>> = callbackFlow {
        val u = uid
        if (u == null) { trySend(emptyList()); close(); return@callbackFlow }
        val reg = firestore.collection("users").document(u).collection("watchProgress")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        val seriesUrl = (data["seriesUrl"] ?: data["animeId"] ?: "").toString()
                        val episode = (data["episode"] ?: data["episodeId"] ?: "").toString()
                        val pos = (data["position"] as? Number)?.toLong() ?: 0L
                        val dur = (data["duration"] as? Number)?.toLong() ?: 0L
                        val prog = (data["progress"] as? Number)?.toInt() ?: if (dur > 0) ((pos.toDouble() / dur) * 100).toInt() else 0
                        ProgressEntity(
                            key = "$seriesUrl|$episode", seriesUrl = seriesUrl, episode = episode,
                            currentTime = pos, duration = dur, progress = prog,
                            updatedAt = (data["updatedAt"] as? com.google.firebase.Timestamp)?.toDate()?.time ?: System.currentTimeMillis(),
                            judul = (data["title"] ?: data["judul"] ?: seriesUrl).toString(),
                            cover = (data["poster"] ?: data["cover"] ?: "").toString()
                        )
                    } catch (_: Exception) {
                        null
                    }
                }?.filter { it.seriesUrl.isNotBlank() } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun upsertProgress(seriesUrl: String, episode: String, currentTime: Long, duration: Long, title: String = "", poster: String = "") {
        val u = uid ?: return
        if (duration < 5) return
        val progress = ((currentTime.toDouble() / duration.toDouble()) * 100).toInt().coerceIn(0, 100)
        val completed = duration > 0 && (currentTime.toDouble() / duration.toDouble()) >= 0.90
        val episodeId = safeDocId(episode.ifEmpty { seriesUrl })
        safe(Unit) {
            firestore.collection("users").document(u).collection("watchProgress").document(episodeId).set(
                mapOf(
                    "animeId" to cleanText(seriesUrl), "episodeId" to cleanText(episodeId, 300),
                    "episodeNumber" to cleanText(episode, 120), "title" to cleanText(title.ifBlank { seriesUrl }),
                    "poster" to poster, "position" to currentTime, "duration" to duration,
                    "progress" to progress, "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "seriesUrl" to cleanText(seriesUrl), "episode" to cleanText(episode, 300)
                ), SetOptions.merge()
            ).await()
            Unit
        }
        try {
            db.historyDao().upsertProgress(
                ProgressEntity(
                    key = "$seriesUrl|$episode", seriesUrl = seriesUrl, episode = episode,
                    currentTime = currentTime, duration = duration, progress = progress,
                    judul = title.ifBlank { seriesUrl }, cover = poster
                )
            )
        } catch (_: Exception) {}
    }

    suspend fun getProgress(seriesUrl: String, episode: String): ProgressEntity? {
        val u = uid
        if (u != null) {
            val remote = safe<ProgressEntity?>(null) {
                val doc = firestore.collection("users").document(u).collection("watchProgress")
                    .document(safeDocId(episode)).get().await()
                if (!doc.exists()) return@safe null
                val data = doc.data ?: return@safe null
                ProgressEntity(
                    key = "$seriesUrl|$episode", seriesUrl = seriesUrl, episode = episode,
                    currentTime = (data["position"] as? Number)?.toLong() ?: 0L,
                    duration = (data["duration"] as? Number)?.toLong() ?: 0L,
                    progress = (data["progress"] as? Number)?.toInt() ?: 0,
                    judul = (data["title"] ?: seriesUrl).toString(),
                    cover = (data["poster"] ?: "").toString()
                )
            }
            if (remote != null) return remote
        }
        return try { db.historyDao().getProgress(seriesUrl, episode) } catch (_: Exception) { null }
    }

    suspend fun clearAllProgress() {
        val u = uid
        if (u != null) {
            safe(Unit) {
                val snap = firestore.collection("users").document(u).collection("watchProgress").get().await()
                for (doc in snap.documents) safe(Unit) { doc.reference.delete().await(); Unit }
            }
            safe(Unit) {
                val snap = firestore.collection("users").document(u).collection("history").get().await()
                for (doc in snap.documents) safe(Unit) { doc.reference.delete().await(); Unit }
            }
        }
        try { db.historyDao().clearAll() } catch (_: Exception) {}
    }

    // ---- KEYS ----

    fun keysFlow(): Flow<Int> = callbackFlow {
        val u = uid
        if (u == null) { trySend(0); close(); return@callbackFlow }
        val reg = firestore.collection("users").document(u).collection("keys").document("config")
            .addSnapshotListener { snap, _ ->
                trySend((snap?.getLong("count") ?: 0L).toInt().coerceIn(0, 6))
            }
        awaitClose { reg.remove() }
    }

    suspend fun getKeys(): Int {
        val u = uid ?: return 0
        return safe(0) {
            val snap = firestore.collection("users").document(u).collection("keys").document("config").get().await()
            (snap.getLong("count") ?: 0L).toInt().coerceIn(0, 6)
        }
    }

    suspend fun addKeys(n: Int): Boolean {
        val u = uid ?: return false
        val current = getKeys()
        if (current >= 6) return false
        val toAdd = minOf(n, 6 - current)
        if (toAdd <= 0) return false
        val ok = safe(false) {
            firestore.collection("users").document(u).collection("keys").document("config")
                .set(mapOf("count" to (current + toAdd), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            true
        }
        if (ok) logActivity("key_earned", extra = "+$toAdd")
        return ok
    }

    suspend fun consumeKey(): Boolean {
        val u = uid ?: return false
        val current = getKeys()
        if (current <= 0) return false
        return safe(false) {
            firestore.collection("users").document(u).collection("keys").document("config")
                .set(mapOf("count" to (current - 1), "updatedAt" to FieldValue.serverTimestamp()), SetOptions.merge()).await()
            true
        }
    }

    // ---- UNLOCKED ANIME ----

    fun unlockedFlow(): Flow<List<UnlockedAnimeEntity>> = callbackFlow {
        val u = uid
        if (u == null) { trySend(emptyList()); close(); return@callbackFlow }
        val reg = firestore.collection("users").document(u).collection("unlockedAnime")
            .addSnapshotListener { snap, _ ->
                val list = snap?.documents?.mapNotNull { doc ->
                    try {
                        val data = doc.data ?: return@mapNotNull null
                        UnlockedAnimeEntity(
                            slug = (data["slug"] ?: doc.id).toString(),
                            judul = (data["judul"] ?: "").toString(),
                            cover = (data["cover"] ?: "").toString(),
                            source = (data["source"] ?: "key").toString()
                        )
                    } catch (_: Exception) {
                        null
                    }
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    suspend fun isUnlocked(slug: String): Boolean {
        val u = uid ?: return false
        val remote = safe(false) {
            firestore.collection("users").document(u).collection("unlockedAnime")
                .document(safeDocId(slug)).get().await().exists()
        }
        return if (remote) true else try {
            db.unlockedDao().isUnlocked(slug)
        } catch (_: Exception) { false }
    }

    suspend fun unlock(slug: String, judul: String = "", cover: String = "", source: String = "key"): Boolean {
        val u = uid ?: return false
        val cleanSlug = safeDocId(slug)
        val ok = safe(false) {
            firestore.collection("users").document(u).collection("unlockedAnime").document(cleanSlug).set(
                mapOf(
                    "slug" to cleanSlug, "judul" to cleanText(judul), "cover" to cover,
                    "source" to source, "unlockedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            true
        }
        if (ok) {
            try { db.unlockedDao().insert(UnlockedAnimeEntity(slug = cleanSlug, judul = judul, cover = cover, source = source)) } catch (_: Exception) {}
            logActivity("unlock", cleanSlug, judul, source)
        }
        return ok
    }

    suspend fun hasUnlocked(slug: String, isPremium: Boolean): Boolean {
        if (isPremium) return true
        return isUnlocked(slug)
    }
}
