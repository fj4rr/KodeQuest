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
) {
    fun toJson(): String = json.encodeToString(serializer(), this)

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        fun fromJson(text: String?): Progress =
            if (text.isNullOrBlank()) Progress() else runCatching { json.decodeFromString(serializer(), text) }.getOrDefault(Progress())
    }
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
