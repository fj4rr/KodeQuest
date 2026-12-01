package com.kodequest.app.game

import com.kodequest.app.data.Progress
import com.kodequest.app.data.tr
import kotlin.random.Random

enum class HatStyle { CAP, WIDE, TALL }

/**
 * Warga kerajaan yang bisa diajak bicara. Warna memakai kode palet pixel art
 * (hat, shirt, pants, accent) supaya logika ini tetap bebas dari Compose.
 */
enum class NpcRole(
    private val titleId: String,
    private val nameId: String,
    val hat: HatStyle,
    val hatColor: Char,
    val shirtColor: Char,
    val pantsColor: Char,
    val accent: Char,
    val minTier: Int,
    /** bangunan yang harus ada (level >= 1) agar NPC muncul; null = selalu */
    val needsBuilding: String?,
    private val titleEn: String,
    private val nameEn: String = nameId,
) {
    ADVISOR("Penasihat Kerajaan", "Mpu Logika", HatStyle.TALL, 'r', 'r', 'm', 'y', 0, null, "Royal Advisor", "Sage Logika"),
    VILLAGER("Warga", "Bu Siti", HatStyle.CAP, 'h', 'G', 'B', 'y', 0, null, "Villager", "Auntie Siti"),
    FARMER("Petani", "Pak Tani Budi", HatStyle.WIDE, 'y', 'o', 'b', 'h', 0, "farm", "Farmer", "Farmer Budi"),
    BLACKSMITH("Pandai Besi", "Empu Gandring", HatStyle.CAP, 'z', 'S', 'm', 'o', 0, null, "Blacksmith"),
    TREASURER("Bendahara", "Nyai Koin", HatStyle.TALL, 'p', 'd', 'z', 'y', 1, null, "Treasurer", "Lady Koin"),
    GUARD("Penjaga Gerbang", "Ksatria Bit", HatStyle.CAP, 's', 'S', 'z', 'r', 1, "wall", "Gate Guard", "Sir Bit"),
    LIBRARIAN("Pustakawan", "Kak Pustaka", HatStyle.CAP, 't', 't', 'n', 'w', 1, "library", "Librarian", "Pustaka"),
    MERCHANT("Saudagar", "Juragan Hex", HatStyle.WIDE, 'r', 'y', 'B', 'r', 2, "market", "Merchant", "Master Hex"),
    FISHERMAN("Nelayan", "Pak Nelayan Jaka", HatStyle.WIDE, 'b', 'c', 'n', 'w', 0, null, "Fisherman", "Jaka the Fisherman"),
    OFFICIAL("Pejabat Istana", "Tuan Patih", HatStyle.TALL, 'n', 'b', 'z', 'y', 3, null, "Royal Official", "Lord Patih");

    val title: String get() = tr(titleId, titleEn)
    val npcName: String get() = tr(nameId, nameEn)
}

data class DialogLine(val text: String, val mood: String = "")

object Dialogs {
    fun availableNpcs(p: Progress): List<NpcRole> {
        val tier = KingdomRules.tierFor(p.xp).index
        return NpcRole.entries.filter { r -> tier >= r.minTier && (r.needsBuilding == null || p.kingdom.level(r.needsBuilding) > 0) }
    }

    /** Rangkaian dialog kontekstual untuk satu NPC. */
    fun talk(role: NpcRole, p: Progress, nowMillis: Long, random: Random = Random(nowMillis / 60_000 + role.ordinal)): List<DialogLine> {
        val k = p.kingdom
        val tier = KingdomRules.tierFor(p.xp)
        val event = k.activeEvent?.let { KingdomRules.eventType(it) }
        val lines = mutableListOf<DialogLine>()

        if (event != null && role != NpcRole.ADVISOR) {
            lines += DialogLine(
                when (role) {
                    NpcRole.GUARD -> tr("Paduka! ${event.name} Pasukan siap, tapi hanya kecerdasan Paduka yang bisa memenangkan pertempuran ini!", "Your Majesty! ${event.name} The troops are ready, but only your brains can win this fight!")
                    NpcRole.FARMER -> tr("Tolong, Paduka! ${event.name} Ladang kami dalam bahaya!", "Help, Your Majesty! ${event.name} Our fields are in danger!")
                    NpcRole.TREASURER -> tr("Jika kita kalah, kas kerajaan bisa terkuras. Mohon segera bertindak, Paduka.", "If we lose, the treasury could get drained. Please act fast, Your Majesty.")
                    NpcRole.FISHERMAN -> tr("Saya lihat sendiri dari perahu... ${event.emoji} itu mengerikan, Paduka!", "I saw it myself from my boat... that ${event.emoji} is terrifying, Your Majesty!")
                    else -> tr("Paduka, ${event.name} Semua warga ketakutan!", "Your Majesty, ${event.name} Everyone is scared!")
                },
                tr("panik", "panic"),
            )
        }

        lines += when (role) {
            NpcRole.ADVISOR -> advisor(p, nowMillis)
            NpcRole.VILLAGER -> listOf(
                DialogLine(
                    if (k.level("house") == 0) tr("Kami masih tidur di gubuk, Paduka. Bisakah dibangunkan rumah yang layak?", "We're still sleeping in huts, Your Majesty. Could we get some proper houses?")
                    else tr("Rumah baru kami hangat sekali! Penduduk sekarang ${KingdomRules.population(k)} jiwa.", "Our new houses are so cozy! We're ${KingdomRules.population(k)} people now."),
                ),
                DialogLine(
                    if (k.level("road") == 0) tr("Jalan di sini becek kalau hujan... jalan batu pasti bikin pedagang mau datang.", "The paths turn to mud when it rains... a stone road would totally bring in traders.")
                    else tr("Jalan barunya mulus! Anak-anak suka main kejar-kejaran di sana.", "The new road is so smooth! The kids love playing tag on it."),
                ),
            )
            NpcRole.FARMER -> listOf(
                DialogLine(
                    when (k.level("farm")) {
                        0 -> tr("Tanah di sini subur, Paduka. Kalau dibangun ladang, panen kita bisa menghidupi desa.", "The soil here is great, Your Majesty. Build a farm and our harvest could feed the whole village.")
                        in 1..3 -> tr("Panen lumayan, Paduka! Ladang level ${k.level("farm")} menghasilkan ${k.level("farm") * 6} koin per jam.", "Decent harvest, Your Majesty! The level ${k.level("farm")} farm makes ${k.level("farm") * 6} coins an hour.")
                        else -> tr("Gandum melimpah! Lumbung sampai penuh. Paduka memang pemimpin yang hebat.", "Wheat everywhere! The barn is packed. You really are a great leader.")
                    },
                ),
                DialogLine(tr("Bertani itu mirip loop, Paduka: tanam, siram, panen, ulangi. Asal kondisi berhentinya jelas, jangan sampai loop tak berujung!", "Farming is basically a loop, Your Majesty: plant, water, harvest, repeat. Just make sure it has an exit condition, no infinite loops!")),
            )
            NpcRole.BLACKSMITH -> listOf(
                DialogLine(
                    if (KingdomRules.defense(k) == 0) tr("Desa kita tanpa pertahanan sama sekali! Bangun tembok, Paduka, sebelum ada yang menyerang.", "We have zero defenses! Build a wall, Your Majesty, before somebody attacks.")
                    else tr("Pertahanan kita sekarang ${KingdomRules.defense(k)}. Setiap 3 poin pertahanan menambah 1 nyawa saat diserang.", "Our defense is ${KingdomRules.defense(k)} now. Every 3 defense points gives 1 extra heart in battle."),
                ),
                DialogLine(
                    listOf(
                        tr("Menempa pedang itu seperti menulis C: kalau salah takaran (pointer), seluruh bilahnya retak.", "Forging a sword is like writing C: get one measurement (pointer) wrong and the whole blade cracks."),
                        tr("Baja Rust tidak pernah berkarat... karena borrow checker selalu memeriksanya, hahaha!", "Rust steel never rusts... because the borrow checker keeps an eye on it, hahaha!"),
                        tr("Palu ini tidak pernah lepas dari tanganku. Tidak seperti memori yang lupa di-free, hmm?", "I never let go of this hammer. Unlike memory somebody forgot to free, hmm?"),
                    ).random(random),
                ),
            )
            NpcRole.TREASURER -> listOf(
                DialogLine(tr("Kas kerajaan saat ini ${p.coins} koin. Pendapatan pajak ${KingdomRules.incomePerHour(k)} koin per jam, Paduka.", "The treasury has ${p.coins} coins. Tax income is ${KingdomRules.incomePerHour(k)} coins per hour, Your Majesty.")),
                DialogLine(
                    if (KingdomRules.pendingIncome(k, nowMillis) > 0) tr("Ada ${KingdomRules.pendingIncome(k, nowMillis)} koin pajak menunggu dikumpulkan. Jangan sampai lewat 12 jam, nanti gudang penuh!", "${KingdomRules.pendingIncome(k, nowMillis)} tax coins are waiting to be collected. Don't leave it past 12 hours, the vault fills up!")
                    else tr("Ingat, Paduka: setiap soal yang dijawab benar menambah ${KingdomRules.COIN_PER_CORRECT} koin ke kas. Belajar adalah investasi terbaik!", "Remember, Your Majesty: every right answer adds ${KingdomRules.COIN_PER_CORRECT} coins to the treasury. Studying is the best investment!"),
                ),
            )
            NpcRole.GUARD -> listOf(
                DialogLine(tr("Sudah ${k.eventsWon} serangan berhasil kita patahkan, Paduka. ${if (k.dragonsSlain > 0) "Termasuk ${k.dragonsSlain} naga!" else "Tapi belum ada naga yang tumbang..."}", "We've fought off ${k.eventsWon} attacks so far, Your Majesty. ${if (k.dragonsSlain > 0) "Including ${k.dragonsSlain} dragon(s)!" else "But no dragon has fallen yet..."}")),
                DialogLine(tr("Prinsip penjaga: jangan percaya siapa pun yang lewat gerbang tanpa diperiksa. Sama seperti validasi input, Paduka!", "Guard rule #1: never trust anyone coming through the gate without checking. Just like input validation, Your Majesty!")),
            )
            NpcRole.LIBRARIAN -> listOf(
                DialogLine(tr("Perpustakaan level ${k.level("library")} memberi bonus ${k.level("library") * 10}% koin setiap kali Paduka menyelesaikan pelajaran.", "The level ${k.level("library")} library gives a ${k.level("library") * 10}% coin bonus every time you finish a lesson.")),
                DialogLine(
                    listOf(
                        tr("Tahukah Paduka? Bahasa C lahir di Bell Labs tahun 1972 untuk menulis ulang UNIX.", "Fun fact: C was born at Bell Labs in 1972 to rewrite UNIX."),
                        tr("Python dinamai dari grup komedi Monty Python, bukan dari ular!", "Python is named after Monty Python the comedy group, not the snake!"),
                        tr("Maskot Rust adalah kepiting bernama Ferris. Lucu, bukan?", "Rust's mascot is a crab called Ferris. Cute, right?"),
                        tr("Dalam x86, register rax menyimpan nilai kembali sebuah fungsi.", "In x86, the rax register holds a function's return value."),
                        tr("Ghidra, alat reverse engineering dari NSA, dibuka sebagai open source tahun 2019.", "Ghidra, the NSA's reverse engineering tool, went open source in 2019."),
                    ).random(random),
                ),
            )
            NpcRole.MERCHANT -> listOf(
                DialogLine(tr("Pasar ramai berkat jalan dan pelabuhan Paduka! Saya membayar pajak ${k.level("market") * 15} koin per jam dari dagangan.", "Business is booming thanks to your roads and harbor! I pay ${k.level("market") * 15} coins of tax per hour.")),
                DialogLine(tr("Saya terima pembayaran dalam hex saja: 0xFF koin untuk sepotong roti. Bercanda, Paduka!", "I only take payment in hex: 0xFF coins for a loaf of bread. Kidding, Your Majesty!")),
            )
            NpcRole.FISHERMAN -> listOf(
                DialogLine(
                    if (k.level("harbor") == 0) tr("Sungai ini penuh ikan, Paduka. Kalau suatu saat ada pelabuhan, kita bisa berdagang ke negeri seberang.", "This river is full of fish, Your Majesty. If we ever get a harbor, we could trade overseas.")
                    else tr("Pelabuhan membuat perahu kami bisa berlayar jauh! Kemarin saya lihat bayangan kraken... semoga hanya mimpi.", "With the harbor our boats can sail far! I saw a kraken's shadow yesterday... hopefully just a dream."),
                ),
                DialogLine(tr("Memancing butuh kesabaran, seperti debugging. Tunggu, amati, lalu tarik di saat yang tepat!", "Fishing takes patience, just like debugging. Wait, watch, then pull at the right moment!")),
            )
            NpcRole.OFFICIAL -> listOf(
                DialogLine(tr("Paduka telah memimpin ${tier.name} ini dengan bijak. Penduduk ${KingdomRules.population(k)} jiwa, ${k.buildings.values.sum()} level bangunan.", "You've ruled this ${tier.name} wisely. ${KingdomRules.population(k)} people, ${k.buildings.values.sum()} building levels.")),
                DialogLine(
                    KingdomRules.nextTier(tier)?.let { tr("Dewan istana menanti: capai Level ${it.minLevel} dan wilayah ini akan diakui sebagai ${it.name}!", "The royal council awaits: reach Level ${it.minLevel} and this land becomes a ${it.name}!") }
                        ?: tr("Kekaisaran Paduka tak tertandingi. Para sejarawan akan menulis namamu.", "Your empire is unmatched. Historians will write about you."),
                ),
            )
        }
        return lines
    }

    private fun advisor(p: Progress, nowMillis: Long): List<DialogLine> {
        val k = p.kingdom
        val tier = KingdomRules.tierFor(p.xp)
        val next = KingdomRules.nextTier(tier)
        val out = mutableListOf<DialogLine>()
        if (k.buildings.isEmpty()) {
            out += DialogLine(tr("Selamat datang, Paduka! Saya Mpu Logika, penasihatmu. Ini ${k.displayName}, masih sebuah ${tier.name}.", "Welcome, Your Majesty! I'm Sage Logika, your advisor. This is ${k.displayName}, still just a ${tier.name}."))
            out += DialogLine(tr("Setiap soal yang kau jawab dan materi yang kau selesaikan memberi KOIN. Pakai koin untuk membangun rumah, ladang, dan jalan.", "Every question you answer and lesson you finish gives you COINS. Spend them on houses, farms, and roads."))
            out += DialogLine(tr("Semakin banyak XP, desamu naik tahap: Desa → Kota Kecil → Kota → Kerajaan → Kekaisaran.", "The more XP you get, the bigger your land grows: Village → Small Town → Town → Kingdom → Empire."))
            out += DialogLine(tr("Hati-hati: kadang musuh datang, bahkan naga! Kalahkan mereka dengan menjawab soal. Sekarang, mulailah dengan membangun Rumah Warga.", "Watch out: enemies show up sometimes, even dragons! Beat them by answering questions. Now, start by building a Villager House."))
        } else {
            out += DialogLine(tier.blurb)
            out += DialogLine(
                next?.let { tr("Tahap berikutnya, ${it.name}, terbuka di Level ${it.minLevel}. Selesaikan pelajaran untuk mengumpulkan XP!", "Next up, ${it.name}, unlocks at Level ${it.minLevel}. Finish lessons to earn XP!") }
                    ?: tr("Paduka sudah mencapai puncak kekuasaan. Teruslah belajar agar kekaisaran tetap jaya!", "You've hit the top, Your Majesty. Keep studying so the empire stays strong!"),
            )
            if (KingdomRules.pendingIncome(k, nowMillis) >= 20) out += DialogLine(tr("Pajak sudah menumpuk. Ketuk tombol \"Kumpulkan\" agar kas bertambah.", "Taxes are piling up. Tap \"Collect\" to fill the treasury."))
            if (k.activeEvent != null) out += DialogLine(tr("Musuh sedang menyerang! Tekan tombol \"Lawan\" dan jawab soal dengan benar. Setiap jawaban benar melukai musuh.", "We're under attack! Hit \"Fight\" and answer the questions. Every right answer hurts the enemy."))
        }
        return out
    }
}
