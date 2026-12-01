package com.kodequest.app.ui

import com.kodequest.app.data.Lang
import com.kodequest.app.data.tr
import com.kodequest.app.data.Progress
import com.kodequest.app.data.ProgressStore
import com.kodequest.app.data.Track
import com.kodequest.app.data.VisualKind
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.Badge
import com.kodequest.app.game.Badges
import com.kodequest.app.game.BattleOutcome
import com.kodequest.app.game.KingdomRules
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
    data class Info(val icon: String, val title: String, val subtitle: String) : GameEvent
}

/** State + aksi utama aplikasi. Tidak bergantung ke Android sehingga mudah dites. */
class AppController(
    private val store: ProgressStore,
    private val scope: CoroutineScope,
    private val today: () -> Long = { LocalDate.now().toEpochDay() },
    private val now: () -> Long = { System.currentTimeMillis() },
) {
    /** Lessons in the current language (same IDs in every language). */
    val tracks: List<Track> get() = Catalog.tracks

    fun nowMillis(): Long = now()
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
                val withXp = KingdomRules.addCoins(Rewards.addXp(mutate(p), amount, today()), KingdomRules.COIN_SMALL_ACTION)
                val (next, b) = Badges.evaluate(withXp, tracks)
                newBadges = b
                next
            }
            events.tryEmit(GameEvent.XpGained(amount, "$reason · +${KingdomRules.COIN_SMALL_ACTION} " + tr("koin", "coins")))
            newBadges.forEach { events.tryEmit(GameEvent.BadgeUnlocked(it)) }
        }
    }

    fun markCyberRead(lessonId: String) = award(
        XpRules.CYBER_READ, tr("Catatan keamanan dibaca", "Security note read"),
        mutate = { it.copy(cyberRead = it.cyberRead + lessonId) },
        alreadyDone = { lessonId in it.cyberRead },
    )

    fun openLab(kind: VisualKind) = award(
        XpRules.LAB_FIRST_OPEN, tr("Lab baru dibuka", "New lab opened"),
        mutate = { it.copy(labsOpened = it.labsOpened + kind.name) },
        alreadyDone = { kind.name in it.labsOpened },
    )

    fun watchVideo(videoId: String) = award(
        XpRules.VIDEO_FIRST_OPEN, tr("Video ditonton", "Video watched"),
        mutate = { it.copy(videosWatched = it.videosWatched + videoId) },
        alreadyDone = { videoId in it.videosWatched },
    )

    // ------------------------------------------------------------ kerajaan

    private suspend fun updateWithBadges(transform: (Progress) -> Progress) {
        var newBadges: List<Badge> = emptyList()
        store.update { p ->
            val (next, b) = Badges.evaluate(transform(p), tracks)
            newBadges = b
            next
        }
        newBadges.forEach { events.tryEmit(GameEvent.BadgeUnlocked(it)) }
    }

    /** Dipanggil saat layar kerajaan dibuka: mulai jam produksi & munculkan event harian. */
    fun enterKingdom() = scope.launch {
        val before = store.progress.first().kingdom.activeEvent
        updateWithBadges { p ->
            val started = if (p.kingdom.lastCollectAt < 0) p.copy(kingdom = p.kingdom.copy(lastCollectAt = now())) else p
            KingdomRules.maybeSpawnEvent(started, today())
        }
        val after = store.progress.first().kingdom.activeEvent
        if (before == null && after != null) {
            val t = KingdomRules.eventType(after)
            events.tryEmit(GameEvent.Info(t.emoji, t.name, tr("Buka kerajaanmu dan pertahankan warga!", "Open your kingdom and defend your people!")))
        }
    }

    fun upgradeBuilding(id: String) = scope.launch {
        val before = store.progress.first()
        updateWithBadges { KingdomRules.upgrade(it, id) }
        val after = store.progress.first()
        if (after.kingdom.level(id) > before.kingdom.level(id)) {
            val b = KingdomRules.building(id)
            events.tryEmit(GameEvent.Info(b.emoji, "${b.name} Lv ${after.kingdom.level(id)}", b.effect))
        }
    }

    suspend fun collectIncome(): Int {
        var amount = 0
        updateWithBadges { p ->
            val (next, a) = KingdomRules.collect(p, now())
            amount = a
            next
        }
        return amount
    }

    suspend fun resolveBattle(won: Boolean): BattleOutcome {
        var outcome: BattleOutcome? = null
        updateWithBadges { p ->
            val (next, o) = KingdomRules.resolveBattle(p, won, today())
            outcome = o
            next
        }
        return outcome ?: BattleOutcome(false, 0, 0, "")
    }

    fun markIntroSeen() = scope.launch { store.update { it.copy(kingdom = it.kingdom.copy(introSeen = true)) } }

    fun renameKingdom(name: String) = scope.launch {
        val clean = name.trim().take(24)
        if (clean.isNotEmpty()) store.update { it.copy(kingdom = it.kingdom.copy(name = clean)) }
    }

    fun setAudio(sound: Boolean, music: Boolean) = scope.launch { store.update { it.copy(soundOn = sound, musicOn = music) } }

    fun setDailyGoal(goal: Int) = scope.launch { store.update { it.copy(dailyGoal = goal) } }

    fun setLanguage(lang: Lang) = scope.launch { store.update { it.copy(language = lang.code) } }

    fun resetProgress() = scope.launch { store.update { Progress(language = it.language) } }
}
