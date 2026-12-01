package com.kodequest.app.ui

import com.kodequest.app.data.Progress
import com.kodequest.app.data.ProgressStore
import com.kodequest.app.data.Track
import com.kodequest.app.data.VisualKind
import com.kodequest.app.game.Badge
import com.kodequest.app.game.Badges
import com.kodequest.app.game.Rewards
import com.kodequest.app.game.SessionResult
import com.kodequest.app.game.XpRules
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Event singkat yang ditampilkan sebagai toast/pop-up. */
sealed interface GameEvent {
    data class BadgeUnlocked(val badge: Badge) : GameEvent
    data class XpGained(val amount: Int, val reason: String) : GameEvent
}

/** State + aksi utama aplikasi. Tidak bergantung ke Android sehingga mudah dites. */
class AppController(
    private val store: ProgressStore,
    val tracks: List<Track>,
    private val scope: CoroutineScope,
    private val today: () -> Long = { LocalDate.now().toEpochDay() },
) {
    val progress: StateFlow<Progress> = store.progress.stateIn(scope, SharingStarted.Eagerly, Progress())
    val events = MutableSharedFlow<GameEvent>(extraBufferCapacity = 8)

    fun todayEpochDay(): Long = today()

    suspend fun finishLesson(lessonId: String, correct: Int, total: Int, rawXp: Int): SessionResult {
        var result: SessionResult? = null
        store.update { p ->
            val (next, r) = Rewards.finishLesson(p, tracks, lessonId, correct, total, rawXp, today())
            result = r
            next
        }
        val r = result ?: error("update tidak dijalankan")
        r.newBadges.forEach { events.tryEmit(GameEvent.BadgeUnlocked(it)) }
        return r
    }

    private fun award(amount: Int, reason: String, mutate: (Progress) -> Progress, alreadyDone: (Progress) -> Boolean) {
        scope.launch {
            if (alreadyDone(store.progress.first())) return@launch
            var newBadges: List<Badge> = emptyList()
            store.update { p ->
                if (alreadyDone(p)) return@update p
                val withXp = Rewards.addXp(mutate(p), amount, today())
                val (next, b) = Badges.evaluate(withXp, tracks)
                newBadges = b
                next
            }
            events.tryEmit(GameEvent.XpGained(amount, reason))
            newBadges.forEach { events.tryEmit(GameEvent.BadgeUnlocked(it)) }
        }
    }

    fun markCyberRead(lessonId: String) = award(
        XpRules.CYBER_READ, "Catatan keamanan dibaca",
        mutate = { it.copy(cyberRead = it.cyberRead + lessonId) },
        alreadyDone = { lessonId in it.cyberRead },
    )

    fun openLab(kind: VisualKind) = award(
        XpRules.LAB_FIRST_OPEN, "Lab baru dibuka",
        mutate = { it.copy(labsOpened = it.labsOpened + kind.name) },
        alreadyDone = { kind.name in it.labsOpened },
    )

    fun watchVideo(videoId: String) = award(
        XpRules.VIDEO_FIRST_OPEN, "Video ditonton",
        mutate = { it.copy(videosWatched = it.videosWatched + videoId) },
        alreadyDone = { videoId in it.videosWatched },
    )

    fun setDailyGoal(goal: Int) = scope.launch { store.update { it.copy(dailyGoal = goal) } }

    fun resetProgress() = scope.launch { store.update { Progress() } }
}
