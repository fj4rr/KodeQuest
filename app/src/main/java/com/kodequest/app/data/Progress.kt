package com.kodequest.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Seluruh progres pemain. Disimpan sebagai JSON. */
@Serializable
data class Progress(
    val xp: Int = 0,
    /** lessonId -> bintang (1..3) */
    val completed: Map<String, Int> = emptyMap(),
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val lastActiveDay: Long = -1,
    /** epochDay -> XP yang didapat hari itu (disimpan 60 hari terakhir) */
    val dailyXp: Map<Long, Int> = emptyMap(),
    val badges: Set<String> = emptySet(),
    val perfectRuns: Int = 0,
    val correctAnswers: Int = 0,
    val cyberRead: Set<String> = emptySet(),
    val labsOpened: Set<String> = emptySet(),
    val videosWatched: Set<String> = emptySet(),
    val dailyGoal: Int = 50,
    /** Koin untuk membangun kerajaan. */
    val coins: Int = 0,
    val kingdom: KingdomState = KingdomState(),
    val soundOn: Boolean = true,
    val musicOn: Boolean = true,
    /** "id" / "en"; empty = not chosen yet (follow device language). */
    val language: String = "",
) {
    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        fun fromJson(text: String?): Progress =
            if (text.isNullOrBlank()) Progress() else runCatching { json.decodeFromString(serializer(), text) }.getOrDefault(Progress())
    }
}

/** Event yang sedang berlangsung di kerajaan (misalnya naga menyerang). */
@Serializable
data class ActiveEvent(
    val type: String,
    val seed: Long,
    val isBoss: Boolean = false,
)

/** State game simulasi kerajaan. */
@Serializable
data class KingdomState(
    val name: String = "Desa Kode",
    /** buildingId -> level (0 = belum dibangun) */
    val buildings: Map<String, Int> = emptyMap(),
    /** waktu (epoch millis) terakhir pajak/hasil panen dikumpulkan; -1 = belum mulai */
    val lastCollectAt: Long = -1,
    val activeEvent: ActiveEvent? = null,
    val lastEventDay: Long = -1,
    /** tier tertinggi yang boss-nya sudah dikalahkan/dimunculkan */
    val bossTierSpawned: Int = 0,
    val eventsWon: Int = 0,
    val eventsLost: Int = 0,
    val dragonsSlain: Int = 0,
    val totalCoinsEarned: Int = 0,
    /** The advisor's welcome tutorial was already shown. */
    val introSeen: Boolean = false,
) {
    fun level(id: String): Int = buildings[id] ?: 0

    /** Name to show: the default name follows the app language, a custom name stays as typed. */
    val displayName: String get() = if (name == "Desa Kode") tr("Desa Kode", "Code Village") else name
}

/** Abstraksi penyimpanan, supaya UI & logika tidak bergantung ke Android. */
interface ProgressStore {
    val progress: Flow<Progress>
    suspend fun update(transform: (Progress) -> Progress)
}

class InMemoryProgressStore(initial: Progress = Progress()) : ProgressStore {
    private val state = MutableStateFlow(initial)
    override val progress: StateFlow<Progress> = state
    override suspend fun update(transform: (Progress) -> Progress) = state.update(transform)
}
