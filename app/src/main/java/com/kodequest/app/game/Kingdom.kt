package com.kodequest.app.game

import com.kodequest.app.data.ActiveEvent
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.KingdomState
import com.kodequest.app.data.Progress
import com.kodequest.app.data.Track
import com.kodequest.app.data.tr
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

/** Tahap perkembangan pemukiman, naik mengikuti level XP pemain. */
data class Tier(val index: Int, val name: String, val emoji: String, val minLevel: Int, val blurb: String)

enum class BuildingKind { ECONOMY, DEFENSE, KNOWLEDGE, PRESTIGE }

data class BuildingType(
    val id: String,
    val name: String,
    val emoji: String,
    val kind: BuildingKind,
    val unlockTier: Int,
    val baseCost: Int,
    val growth: Double,
    val maxLevel: Int,
    val effect: String,
)

data class EventType(
    val id: String,
    val name: String,
    val emoji: String,
    val intro: String,
    val minTier: Int,
    val enemyHp: Int,
    val rewardCoins: Int,
    val rewardXp: Int,
    /** persentase koin yang hilang jika kalah (sebelum dikurangi pertahanan) */
    val penaltyPercent: Int,
    val weight: Int,
    val isDragon: Boolean = false,
)

data class BattleOutcome(val won: Boolean, val coinsDelta: Int, val xpGained: Int, val message: String)

object KingdomRules {
    // Getters (not stored lists) so names follow the current language.
    val tiers: List<Tier> get() = listOf(
        Tier(0, tr("Desa Kecil", "Hamlet"), "🛖", 1, tr("Beberapa gubuk di tepi sungai. Semua kerajaan besar dimulai dari sini.", "A few huts by the river. Every great kingdom starts somewhere.")),
        Tier(1, tr("Desa", "Village"), "🏡", 3, tr("Warga mulai berdatangan. Saatnya membangun tembok, ada kabar naga terlihat di gunung...", "People are moving in. Time to build a wall, someone spotted a dragon on the mountain...")),
        Tier(2, tr("Kota Kecil", "Small Town"), "🏘️", 5, tr("Pasar dan menara pemanah terbuka. Pedagang dari jauh mulai singgah.", "Markets and archer towers unlocked. Traders from far away start dropping by.")),
        Tier(3, tr("Kota", "Town"), "🏙️", 8, tr("Kota yang ramai dengan akademi sendiri. Musuh makin kuat.", "A busy town with its own academy. Enemies are getting tougher.")),
        Tier(4, tr("Kerajaan", "Kingdom"), "🏰", 12, tr("Istana berdiri megah. Kamu kini seorang penguasa!", "Your castle stands tall. You're a real ruler now!")),
        Tier(5, tr("Kekaisaran", "Empire"), "👑", 16, tr("Kekuasaanmu terbentang sampai ke seberang lautan.", "Your rule stretches all the way across the sea.")),
    )

    fun tierFor(xp: Int): Tier {
        val lvl = Levels.levelFor(xp)
        return tiers.last { lvl >= it.minLevel }
    }

    fun nextTier(t: Tier): Tier? = tiers.getOrNull(t.index + 1)

    val buildings: List<BuildingType> get() = listOf(
        BuildingType("house", tr("Rumah Warga", "Villager House"), "🏠", BuildingKind.ECONOMY, 0, 30, 1.45, 10, tr("+6 penduduk, +4 koin/jam per level", "+6 people, +4 coins/hour per level")),
        BuildingType("farm", tr("Ladang", "Farm"), "🌾", BuildingKind.ECONOMY, 0, 40, 1.5, 10, tr("+6 koin/jam per level", "+6 coins/hour per level")),
        BuildingType("road", tr("Jalan", "Road"), "🛤️", BuildingKind.ECONOMY, 0, 25, 1.6, 6, tr("+8% semua penghasilan per level", "+8% all income per level")),
        BuildingType("wall", tr("Tembok Kayu", "Wooden Wall"), "🧱", BuildingKind.DEFENSE, 1, 60, 1.55, 8, tr("+1 pertahanan per level", "+1 defense per level")),
        BuildingType("library", tr("Perpustakaan", "Library"), "📚", BuildingKind.KNOWLEDGE, 1, 80, 1.6, 5, tr("+10% koin dari belajar per level", "+10% study coins per level")),
        BuildingType("market", tr("Pasar", "Market"), "🏪", BuildingKind.ECONOMY, 2, 120, 1.55, 8, tr("+15 koin/jam per level", "+15 coins/hour per level")),
        BuildingType("tower", tr("Menara Pemanah", "Archer Tower"), "🏯", BuildingKind.DEFENSE, 2, 150, 1.6, 6, tr("+2 pertahanan per level", "+2 defense per level")),
        BuildingType("academy", tr("Akademi Hacker", "Hacker Academy"), "🏫", BuildingKind.KNOWLEDGE, 3, 250, 1.65, 5, tr("+1 koin per jawaban benar per level", "+1 coin per correct answer per level")),
        BuildingType("forge", tr("Pandai Besi", "Blacksmith"), "⚒️", BuildingKind.DEFENSE, 3, 220, 1.6, 5, tr("+1 pertahanan & +8 koin/jam per level", "+1 defense & +8 coins/hour per level")),
        BuildingType("castle", tr("Istana", "Castle"), "🏰", BuildingKind.PRESTIGE, 4, 800, 1.8, 5, tr("+25% semua penghasilan & +20 penduduk per level", "+25% all income & +20 people per level")),
        BuildingType("harbor", tr("Pelabuhan", "Harbor"), "⚓", BuildingKind.ECONOMY, 5, 1200, 1.7, 5, tr("+40 koin/jam per level", "+40 coins/hour per level")),
    )

    fun building(id: String): BuildingType = buildings.first { it.id == id }

    /** Level maksimum yang diizinkan tier saat ini. */
    fun maxLevelAt(b: BuildingType, tier: Tier): Int = minOf(b.maxLevel, (tier.index + 1) * 2)

    fun upgradeCost(b: BuildingType, currentLevel: Int): Int = (b.baseCost * b.growth.pow(currentLevel)).roundToInt()

    sealed interface UpgradeCheck {
        data object Ok : UpgradeCheck
        data class Locked(val tier: Tier) : UpgradeCheck
        data object MaxedForTier : UpgradeCheck
        data object Maxed : UpgradeCheck
        data class NotEnoughCoins(val need: Int) : UpgradeCheck
    }

    fun canUpgrade(p: Progress, b: BuildingType): UpgradeCheck {
        val tier = tierFor(p.xp)
        val lvl = p.kingdom.level(b.id)
        return when {
            tier.index < b.unlockTier -> UpgradeCheck.Locked(tiers[b.unlockTier])
            lvl >= b.maxLevel -> UpgradeCheck.Maxed
            lvl >= maxLevelAt(b, tier) -> UpgradeCheck.MaxedForTier
            p.coins < upgradeCost(b, lvl) -> UpgradeCheck.NotEnoughCoins(upgradeCost(b, lvl) - p.coins)
            else -> UpgradeCheck.Ok
        }
    }

    fun upgrade(p: Progress, id: String): Progress {
        val b = building(id)
        if (canUpgrade(p, b) != UpgradeCheck.Ok) return p
        val lvl = p.kingdom.level(id)
        return p.copy(
            coins = p.coins - upgradeCost(b, lvl),
            kingdom = p.kingdom.copy(buildings = p.kingdom.buildings + (id to lvl + 1)),
        )
    }

    // ---------------------------------------------------------------- statistik

    fun population(k: KingdomState): Int = 5 + k.level("house") * 6 + k.level("castle") * 20

    fun defense(k: KingdomState): Int = k.level("wall") + k.level("tower") * 2 + k.level("forge")

    fun incomePerHour(k: KingdomState): Int {
        val base = 2 + k.level("house") * 4 + k.level("farm") * 6 + k.level("market") * 15 +
            k.level("forge") * 8 + k.level("harbor") * 40
        val mult = 1.0 + k.level("road") * 0.08 + k.level("castle") * 0.25
        return (base * mult).roundToInt()
    }

    const val MAX_IDLE_HOURS = 12.0

    /** Koin yang menumpuk sejak terakhir dikumpulkan (maks 12 jam). */
    fun pendingIncome(k: KingdomState, nowMillis: Long): Int {
        if (k.lastCollectAt < 0) return 0
        val hours = ((nowMillis - k.lastCollectAt).coerceAtLeast(0) / 3_600_000.0).coerceAtMost(MAX_IDLE_HOURS)
        return (incomePerHour(k) * hours).toInt()
    }

    fun collect(p: Progress, nowMillis: Long): Pair<Progress, Int> {
        val k = p.kingdom
        if (k.lastCollectAt < 0) return p.copy(kingdom = k.copy(lastCollectAt = nowMillis)) to 0
        val amount = pendingIncome(k, nowMillis)
        if (amount <= 0) return p to 0
        return addCoins(p, amount).copy().let { it.copy(kingdom = it.kingdom.copy(lastCollectAt = nowMillis)) } to amount
    }

    fun addCoins(p: Progress, amount: Int): Progress {
        if (amount == 0) return p
        val earned = if (amount > 0) amount else 0
        return p.copy(
            coins = (p.coins + amount).coerceAtLeast(0),
            kingdom = p.kingdom.copy(totalCoinsEarned = p.kingdom.totalCoinsEarned + earned),
        )
    }

    // ---------------------------------------------------------------- koin dari belajar

    const val COIN_PER_CORRECT = 2
    const val COIN_LESSON_PASS = 15
    const val COIN_PERFECT = 10
    const val COIN_SMALL_ACTION = 3

    fun lessonCoins(k: KingdomState, correct: Int, passed: Boolean, perfect: Boolean, replay: Boolean): Int {
        val base = correct * (COIN_PER_CORRECT + k.level("academy")) +
            (if (passed) COIN_LESSON_PASS else 0) + (if (perfect) COIN_PERFECT else 0)
        val withLibrary = base * (1.0 + k.level("library") * 0.10)
        return (withLibrary * (if (replay) 0.5 else 1.0)).roundToInt()
    }

    // ---------------------------------------------------------------- event

    val events: List<EventType> get() = listOf(
        EventType("bandit", tr("Perampok di Gerbang", "Bandits at the Gate"), "🗡️", tr("Sekelompok perampok mengepung desa dan menuntut upeti! Jawab soal untuk mengusir mereka.", "A gang of bandits surrounds the village demanding tribute! Answer questions to chase them off."), 0, 3, 50, 20, 10, 5),
        EventType("riddle", tr("Penyihir Pengembara", "Wandering Wizard"), "🧙", tr("Seorang penyihir menantangmu adu teka-teki. Menang = hadiah emas, kalah = tidak rugi apa-apa.", "A wizard challenges you to a riddle duel. Win = gold, lose = nothing lost."), 0, 2, 40, 15, 0, 3),
        EventType("dragon", tr("Naga Merah Menyerang!", "Red Dragon Attack!"), "🐉", tr("Naga merah turun dari gunung dan menyemburkan api ke ladang! Setiap jawaban benar adalah anak panah ke arahnya.", "A red dragon swoops down from the mountain and torches the farms! Every right answer is an arrow in its face."), 1, 5, 120, 40, 15, 4, isDragon = true),
        EventType("ransomware", tr("Ransomware di Balai Kota", "Ransomware at Town Hall"), "🦠", tr("Server balai kota terenkripsi! Pecahkan soal untuk memulihkan sistem sebelum data warga hilang.", "The town hall server got encrypted! Solve questions to restore it before the citizens' data is gone."), 2, 4, 90, 30, 12, 4),
        EventType("golem", tr("Golem Batu Bangkit", "Stone Golem Rises"), "🗿", tr("Golem raksasa berjalan menuju pasar. Tunjukkan kecerdasanmu untuk meruntuhkannya!", "A giant golem is stomping toward the market. Use your brain to bring it down!"), 2, 5, 110, 35, 12, 3),
        EventType("kraken", tr("Kraken di Pelabuhan", "Kraken in the Harbor"), "🐙", tr("Tentakel raksasa muncul dari laut. Hanya penguasa paling cerdas yang bisa mengusirnya.", "Giant tentacles rise from the sea. Only the smartest ruler can drive it away."), 3, 6, 160, 50, 15, 3),
    )

    val bossEvent: EventType get() = EventType("ancient_dragon", tr("Naga Kuno Mengamuk!", "The Ancient Dragon Awakens!"), "🐲", tr("Kemajuanmu menarik perhatian Naga Kuno! Kalahkan dia untuk membuktikan kau layak memimpin.", "Your progress caught the Ancient Dragon's eye! Beat it to prove you're worthy to rule."), 1, 7, 300, 100, 20, 0, isDragon = true)

    fun eventType(e: ActiveEvent): EventType = if (e.isBoss) bossEvent else events.firstOrNull { it.id == e.type } ?: events.first()

    /**
     * Munculkan event bila waktunya: boss saat tier baru tercapai, atau satu event acak per hari.
     */
    fun maybeSpawnEvent(p: Progress, today: Long, random: Random = Random.Default): Progress {
        val k = p.kingdom
        if (k.activeEvent != null) return p
        val tier = tierFor(p.xp)
        if (tier.index >= 1 && tier.index > k.bossTierSpawned) {
            return p.copy(kingdom = k.copy(activeEvent = ActiveEvent(bossEvent.id, random.nextLong(), isBoss = true), bossTierSpawned = tier.index))
        }
        if (k.lastEventDay >= today) return p
        if (p.completed.isEmpty()) return p   // belum ada materi untuk soal
        val pool = events.filter { it.minTier <= tier.index }
        val total = pool.sumOf { it.weight }
        var roll = random.nextInt(total)
        val chosen = pool.first { roll -= it.weight; roll < 0 }
        return p.copy(kingdom = k.copy(activeEvent = ActiveEvent(chosen.id, random.nextLong()), lastEventDay = today))
    }

    /** Nyawa desa: 3 + bonus pertahanan. */
    fun villageHearts(k: KingdomState): Int = 3 + defense(k) / 3

    /**
     * Pilih soal untuk pertempuran dari pelajaran yang sudah diselesaikan
     * (atau pelajaran pertama tiap jalur bila belum ada).
     */
    fun battleQuestions(p: Progress, tracks: List<Track>, seed: Long, count: Int): List<Challenge> {
        val all = tracks.flatMap { it.lessons }
        val done = all.filter { it.id in p.completed }
        val source = done.ifEmpty { tracks.mapNotNull { it.lessons.firstOrNull() } }
        val pool = source.flatMap { it.challenges }.filter { it !is Challenge.Arrange }
        val rnd = Random(seed)
        val shuffled = pool.shuffled(rnd)
        return if (shuffled.size >= count) shuffled.take(count) else (shuffled + all.flatMap { it.challenges }.filter { it !is Challenge.Arrange }.shuffled(rnd)).distinct().take(count)
    }

    fun resolveBattle(p: Progress, won: Boolean, today: Long): Pair<Progress, BattleOutcome> {
        val e = p.kingdom.activeEvent ?: return p to BattleOutcome(false, 0, 0, tr("Tidak ada event", "No event"))
        val type = eventType(e)
        val k = p.kingdom.copy(activeEvent = null)
        return if (won) {
            val bonus = (type.rewardCoins * (1 + tierFor(p.xp).index * 0.15)).roundToInt()
            var next = addCoins(p.copy(kingdom = k.copy(eventsWon = k.eventsWon + 1, dragonsSlain = k.dragonsSlain + if (type.isDragon) 1 else 0)), bonus)
            next = Rewards.addXp(next, type.rewardXp, today)
            next to BattleOutcome(true, bonus, type.rewardXp, tr("${type.emoji} ${type.name.removeSuffix("!")} berhasil dikalahkan! Warga bersorak.", "${type.emoji} ${type.name.removeSuffix("!")} defeated! The villagers cheer."))
        } else {
            val pct = (type.penaltyPercent - defense(k)).coerceAtLeast(if (type.penaltyPercent == 0) 0 else 3)
            val loss = (p.coins * pct / 100).coerceAtMost(500)
            val next = p.copy(coins = p.coins - loss, kingdom = k.copy(eventsLost = k.eventsLost + 1))
            next to BattleOutcome(false, -loss, 0, if (loss > 0) tr("Desa kewalahan. Kamu kehilangan $loss koin. Perkuat pertahanan & pelajari lagi materinya!", "The village got overwhelmed. You lost $loss coins. Beef up your defenses and review the lessons!") else tr("Kali ini kamu kalah, tapi tidak ada kerugian. Coba lagi besok!", "You lost this one, but nothing was taken. Try again tomorrow!"))
        }
    }
}
