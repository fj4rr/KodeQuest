package com.kodequest.app.game

import com.kodequest.app.data.Progress
import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.tr
import kotlin.math.roundToInt

/** Aturan XP. Semua angka di satu tempat supaya mudah di-tuning. */
object XpRules {
    const val CORRECT = 10
    const val COMBO_BONUS = 2           // per tingkat combo, maks 5 tingkat
    const val LESSON_COMPLETE = 20
    const val PERFECT_BONUS = 25
    const val CYBER_READ = 5
    const val LAB_FIRST_OPEN = 10
    const val VIDEO_FIRST_OPEN = 5
    const val REPLAY_FACTOR = 0.3       // ulang pelajaran = 30% XP
    const val PASS_RATIO = 0.6          // minimal 60% benar agar pelajaran dianggap lulus

    fun comboBonus(combo: Int): Int = (combo - 1).coerceIn(0, 5) * COMBO_BONUS

    fun stars(correct: Int, total: Int): Int {
        if (total == 0) return 0
        val ratio = correct.toDouble() / total
        return when {
            ratio >= 1.0 -> 3
            ratio >= 0.8 -> 2
            ratio >= PASS_RATIO -> 1
            else -> 0
        }
    }
}

/** Level dan pangkat. XP kumulatif untuk mencapai level n = 50 * n * (n - 1). */
object Levels {
    fun xpForLevel(level: Int): Int = 50 * level * (level - 1)

    fun levelFor(xp: Int): Int {
        var lvl = 1
        while (xpForLevel(lvl + 1) <= xp) lvl++
        return lvl
    }

    /** Progres 0..1 menuju level berikutnya. */
    fun progressInLevel(xp: Int): Float {
        val lvl = levelFor(xp)
        val start = xpForLevel(lvl)
        val end = xpForLevel(lvl + 1)
        return ((xp - start).toFloat() / (end - start)).coerceIn(0f, 1f)
    }

    private val ranks = listOf(
        1 to "Newbie",
        3 to "Script Writer",
        5 to "Bug Hunter",
        8 to "Byte Wrangler",
        12 to "Kernel Hacker",
        16 to "Reverse Engineer",
        20 to "Cyber Sage",
    )

    fun rank(level: Int): String = ranks.last { level >= it.first }.second
}

object Streaks {
    /** Perbarui streak saat ada aktivitas pada [today] (epochDay). */
    fun touch(p: Progress, today: Long): Progress {
        val newStreak = when (p.lastActiveDay) {
            today -> p.streak
            today - 1 -> p.streak + 1
            else -> 1
        }
        return p.copy(streak = newStreak, longestStreak = maxOf(p.longestStreak, newStreak), lastActiveDay = today)
    }

    /** Streak yang ditampilkan: kalau kemarin & hari ini kosong, streak sudah putus. */
    fun displayStreak(p: Progress, today: Long): Int =
        if (p.lastActiveDay >= today - 1) p.streak else 0
}

class Badge(
    val id: String,
    private val titleId: String,
    private val descId: String,
    val icon: String,
    private val titleEn: String = titleId,
    private val descEn: String = descId,
    val unlocked: (Progress, List<Track>) -> Boolean,
) {
    val title: String get() = tr(titleId, titleEn)
    val description: String get() = tr(descId, descEn)
}

object Badges {
    private fun trackDone(p: Progress, tracks: List<Track>, id: TrackId): Boolean {
        val t = tracks.firstOrNull { it.id == id } ?: return false
        return t.lessons.isNotEmpty() && t.lessons.all { it.id in p.completed }
    }

    val all: List<Badge> = listOf(
        Badge("first_blood", "First Blood", "Selesaikan pelajaran pertamamu", "🩸", "First Blood", "Finish your first lesson") { p, _ -> p.completed.isNotEmpty() },
        Badge("streak_3", "Panas!", "Streak 3 hari", "🔥", "On Fire!", "3-day streak") { p, _ -> p.longestStreak >= 3 },
        Badge("streak_7", "Seminggu Penuh", "Streak 7 hari", "⚡", "Full Week", "7-day streak") { p, _ -> p.longestStreak >= 7 },
        Badge("streak_30", "Tak Terhentikan", "Streak 30 hari", "🌋", "Unstoppable", "30-day streak") { p, _ -> p.longestStreak >= 30 },
        Badge("perfect", "Flawless", "Selesaikan pelajaran tanpa salah", "💎", "Flawless", "Finish a lesson with zero mistakes") { p, _ -> p.perfectRuns >= 1 },
        Badge("perfect_10", "Sniper", "10 pelajaran sempurna", "🎯", "Sniper", "10 perfect lessons") { p, _ -> p.perfectRuns >= 10 },
        Badge("answers_100", "Seratus Benar", "Jawab 100 soal dengan benar", "💯", "Hundred Club", "Answer 100 questions correctly") { p, _ -> p.correctAnswers >= 100 },
        Badge("c_master", "Pointer Master", "Tamatkan jalur C", "🧷", "Pointer Master", "Complete the C track") { p, t -> trackDone(p, t, TrackId.C) },
        Badge("py_master", "Pythonista", "Tamatkan jalur Python", "🐍", "Pythonista", "Complete the Python track") { p, t -> trackDone(p, t, TrackId.PYTHON) },
        Badge("rust_master", "Borrow Checker Tamer", "Tamatkan jalur Rust", "🦀", "Borrow Checker Tamer", "Complete the Rust track") { p, t -> trackDone(p, t, TrackId.RUST) },
        Badge("asm_master", "Reverse Engineer", "Tamatkan jalur Assembly & RE", "🔬", "Reverse Engineer", "Complete the Assembly & RE track") { p, t -> trackDone(p, t, TrackId.ASM) },
        Badge("polyglot", "Polyglot", "Selesaikan minimal 1 pelajaran di keempat jalur", "🌐", "Polyglot", "Finish at least 1 lesson in all four tracks") { p, t ->
            t.all { track -> track.lessons.any { it.id in p.completed } }
        },
        Badge("blue_team", "Blue Team Defender", "Baca 5 catatan keamanan", "🛡️", "Blue Team Defender", "Read 5 security notes") { p, _ -> p.cyberRead.size >= 5 },
        Badge("lab_rat", "Lab Rat", "Buka semua lab visualisasi", "🧪", "Lab Rat", "Open every visualization lab") { p, _ -> p.labsOpened.size >= 6 },
        Badge("cinephile", "Sinefil", "Tonton 5 video materi", "🎬", "Cinephile", "Watch 5 lesson videos") { p, _ -> p.videosWatched.size >= 5 },
        Badge("xp_1000", "Seribu XP", "Kumpulkan 1000 XP", "🏆", "Thousand XP", "Earn 1000 XP") { p, _ -> p.xp >= 1000 },
        Badge("first_build", "Peletak Batu Pertama", "Bangun bangunan pertamamu", "🧱", "First Stone", "Build your first building") { p, _ -> p.kingdom.buildings.values.any { it > 0 } },
        Badge("architect", "Arsitek", "Total 15 level bangunan", "📐", "Architect", "15 building levels in total") { p, _ -> p.kingdom.buildings.values.sum() >= 15 },
        Badge("defender", "Pembela Desa", "Menangkan 3 event", "⚔️", "Village Defender", "Win 3 events") { p, _ -> p.kingdom.eventsWon >= 3 },
        Badge("dragon_slayer", "Pembasmi Naga", "Kalahkan seekor naga", "🐉", "Dragon Slayer", "Defeat a dragon") { p, _ -> p.kingdom.dragonsSlain >= 1 },
        Badge("town", "Wali Kota", "Kembangkan desamu menjadi Kota Kecil", "🏘️", "Mayor", "Grow your village into a Small Town") { p, _ -> KingdomRules.tierFor(p.xp).index >= 2 },
        Badge("ruler", "Sang Penguasa", "Capai tahap Kerajaan", "👑", "The Ruler", "Reach the Kingdom tier") { p, _ -> KingdomRules.tierFor(p.xp).index >= 4 },
        Badge("rich", "Saudagar", "Kumpulkan total 2000 koin", "💰", "Tycoon", "Earn 2000 coins in total") { p, _ -> p.kingdom.totalCoinsEarned >= 2000 },
    )

    fun byId(id: String): Badge? = all.firstOrNull { it.id == id }

    /** Kembalikan progres dengan badge baru + daftar badge yang baru terbuka. */
    fun evaluate(p: Progress, tracks: List<Track>): Pair<Progress, List<Badge>> {
        val newly = all.filter { it.id !in p.badges && it.unlocked(p, tracks) }
        if (newly.isEmpty()) return p to emptyList()
        return p.copy(badges = p.badges + newly.map { it.id }) to newly
    }
}

/** Hasil sebuah sesi tantangan. */
data class SessionResult(
    val lessonId: String,
    val correct: Int,
    val total: Int,
    val earnedXp: Int,
    val stars: Int,
    val passed: Boolean,
    val firstClear: Boolean,
    val levelBefore: Int,
    val levelAfter: Int,
    val newBadges: List<Badge>,
    val coinsEarned: Int = 0,
)

object Rewards {
    fun addXp(p: Progress, amount: Int, today: Long): Progress {
        if (amount <= 0) return p
        val daily = (p.dailyXp + (today to (p.dailyXp[today] ?: 0) + amount)).filterKeys { it > today - 60 }
        return Streaks.touch(p.copy(xp = p.xp + amount, dailyXp = daily), today)
    }

    /**
     * Terapkan hasil sesi ke progres.
     * [rawXp] adalah XP dari jawaban benar + combo selama sesi.
     */
    fun finishLesson(
        p: Progress,
        tracks: List<Track>,
        lessonId: String,
        correct: Int,
        total: Int,
        rawXp: Int,
        today: Long,
    ): Pair<Progress, SessionResult> {
        val stars = XpRules.stars(correct, total)
        val passed = stars > 0
        val firstClear = passed && lessonId !in p.completed
        val perfect = total > 0 && correct == total
        var xp = rawXp
        if (passed) xp += XpRules.LESSON_COMPLETE
        if (perfect) xp += XpRules.PERFECT_BONUS
        if (!firstClear && lessonId in p.completed) xp = (xp * XpRules.REPLAY_FACTOR).roundToInt()

        val levelBefore = Levels.levelFor(p.xp)
        var next = addXp(p, xp, today).copy(correctAnswers = p.correctAnswers + correct)
        if (passed) {
            val best = maxOf(stars, p.completed[lessonId] ?: 0)
            next = next.copy(completed = next.completed + (lessonId to best))
        }
        if (perfect) next = next.copy(perfectRuns = next.perfectRuns + 1)
        val coins = KingdomRules.lessonCoins(p.kingdom, correct, passed, perfect, replay = lessonId in p.completed)
        next = KingdomRules.addCoins(next, coins)
        val (withBadges, badges) = Badges.evaluate(next, tracks)
        return withBadges to SessionResult(
            lessonId, correct, total, xp, stars, passed, firstClear,
            levelBefore, Levels.levelFor(withBadges.xp), badges, coins,
        )
    }
}
