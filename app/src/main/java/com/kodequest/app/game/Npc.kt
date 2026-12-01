package com.kodequest.app.game

import com.kodequest.app.data.Progress
import kotlin.random.Random

enum class HatStyle { CAP, WIDE, TALL }

/**
 * Warga kerajaan yang bisa diajak bicara. Warna memakai kode palet pixel art
 * (hat, shirt, pants, accent) supaya logika ini tetap bebas dari Compose.
 */
enum class NpcRole(
    val title: String,
    val npcName: String,
    val hat: HatStyle,
    val hatColor: Char,
    val shirtColor: Char,
    val pantsColor: Char,
    val accent: Char,
    val minTier: Int,
    /** bangunan yang harus ada (level >= 1) agar NPC muncul; null = selalu */
    val needsBuilding: String?,
) {
    ADVISOR("Penasihat Kerajaan", "Mpu Logika", HatStyle.TALL, 'r', 'r', 'm', 'y', 0, null),
    VILLAGER("Warga", "Bu Siti", HatStyle.CAP, 'h', 'G', 'B', 'y', 0, null),
    FARMER("Petani", "Pak Tani Budi", HatStyle.WIDE, 'y', 'o', 'b', 'h', 0, "farm"),
    BLACKSMITH("Pandai Besi", "Empu Gandring", HatStyle.CAP, 'z', 'S', 'm', 'o', 0, null),
    TREASURER("Bendahara", "Nyai Koin", HatStyle.TALL, 'p', 'd', 'z', 'y', 1, null),
    GUARD("Penjaga Gerbang", "Ksatria Bit", HatStyle.CAP, 's', 'S', 'z', 'r', 1, "wall"),
    LIBRARIAN("Pustakawan", "Kak Pustaka", HatStyle.CAP, 't', 't', 'n', 'w', 1, "library"),
    MERCHANT("Saudagar", "Juragan Hex", HatStyle.WIDE, 'r', 'y', 'B', 'r', 2, "market"),
    FISHERMAN("Nelayan", "Pak Nelayan Jaka", HatStyle.WIDE, 'b', 'c', 'n', 'w', 0, null),
    OFFICIAL("Pejabat Istana", "Tuan Patih", HatStyle.TALL, 'n', 'b', 'z', 'y', 3, null),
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
                    NpcRole.GUARD -> "Paduka! ${event.name} Pasukan siap, tapi hanya kecerdasan Paduka yang bisa memenangkan pertempuran ini!"
                    NpcRole.FARMER -> "Tolong, Paduka! ${event.name} Ladang kami dalam bahaya!"
                    NpcRole.TREASURER -> "Jika kita kalah, kas kerajaan bisa terkuras. Mohon segera bertindak, Paduka."
                    NpcRole.FISHERMAN -> "Saya lihat sendiri dari perahu... ${event.emoji} itu mengerikan, Paduka!"
                    else -> "Paduka, ${event.name} Semua warga ketakutan!"
                },
                "panik",
            )
        }

        lines += when (role) {
            NpcRole.ADVISOR -> advisor(p, nowMillis)
            NpcRole.VILLAGER -> listOf(
                DialogLine(
                    if (k.level("house") == 0) "Kami masih tidur di gubuk, Paduka. Bisakah dibangunkan rumah yang layak?"
                    else "Rumah baru kami hangat sekali! Penduduk sekarang ${KingdomRules.population(k)} jiwa.",
                ),
                DialogLine(
                    if (k.level("road") == 0) "Jalan di sini becek kalau hujan... jalan batu pasti bikin pedagang mau datang."
                    else "Jalan barunya mulus! Anak-anak suka main kejar-kejaran di sana.",
                ),
            )
            NpcRole.FARMER -> listOf(
                DialogLine(
                    when (k.level("farm")) {
                        0 -> "Tanah di sini subur, Paduka. Kalau dibangun ladang, panen kita bisa menghidupi desa."
                        in 1..3 -> "Panen lumayan, Paduka! Ladang level ${k.level("farm")} menghasilkan ${k.level("farm") * 6} koin per jam."
                        else -> "Gandum melimpah! Lumbung sampai penuh. Paduka memang pemimpin yang hebat."
                    },
                ),
                DialogLine("Bertani itu mirip loop, Paduka: tanam, siram, panen, ulangi. Asal kondisi berhentinya jelas, jangan sampai loop tak berujung!"),
            )
            NpcRole.BLACKSMITH -> listOf(
                DialogLine(
                    if (KingdomRules.defense(k) == 0) "Desa kita tanpa pertahanan sama sekali! Bangun tembok, Paduka, sebelum ada yang menyerang."
                    else "Pertahanan kita sekarang ${KingdomRules.defense(k)}. Setiap 3 poin pertahanan menambah 1 nyawa saat diserang.",
                ),
                DialogLine(
                    listOf(
                        "Menempa pedang itu seperti menulis C: kalau salah takaran (pointer), seluruh bilahnya retak.",
                        "Baja Rust tidak pernah berkarat... karena borrow checker selalu memeriksanya, hahaha!",
                        "Palu ini tidak pernah lepas dari tanganku. Tidak seperti memori yang lupa di-free, hmm?",
                    ).random(random),
                ),
            )
            NpcRole.TREASURER -> listOf(
                DialogLine("Kas kerajaan saat ini ${p.coins} koin. Pendapatan pajak ${KingdomRules.incomePerHour(k)} koin per jam, Paduka."),
                DialogLine(
                    if (KingdomRules.pendingIncome(k, nowMillis) > 0) "Ada ${KingdomRules.pendingIncome(k, nowMillis)} koin pajak menunggu dikumpulkan. Jangan sampai lewat 12 jam, nanti gudang penuh!"
                    else "Ingat, Paduka: setiap soal yang dijawab benar menambah ${KingdomRules.COIN_PER_CORRECT} koin ke kas. Belajar adalah investasi terbaik!",
                ),
            )
            NpcRole.GUARD -> listOf(
                DialogLine("Sudah ${k.eventsWon} serangan berhasil kita patahkan, Paduka. ${if (k.dragonsSlain > 0) "Termasuk ${k.dragonsSlain} naga!" else "Tapi belum ada naga yang tumbang..."}"),
                DialogLine("Prinsip penjaga: jangan percaya siapa pun yang lewat gerbang tanpa diperiksa. Sama seperti validasi input, Paduka!"),
            )
            NpcRole.LIBRARIAN -> listOf(
                DialogLine("Perpustakaan level ${k.level("library")} memberi bonus ${k.level("library") * 10}% koin setiap kali Paduka menyelesaikan pelajaran."),
                DialogLine(
                    listOf(
                        "Tahukah Paduka? Bahasa C lahir di Bell Labs tahun 1972 untuk menulis ulang UNIX.",
                        "Python dinamai dari grup komedi Monty Python, bukan dari ular!",
                        "Maskot Rust adalah kepiting bernama Ferris. Lucu, bukan?",
                        "Dalam x86, register rax menyimpan nilai kembali sebuah fungsi.",
                        "Ghidra, alat reverse engineering dari NSA, dibuka sebagai open source tahun 2019.",
                    ).random(random),
                ),
            )
            NpcRole.MERCHANT -> listOf(
                DialogLine("Pasar ramai berkat jalan dan pelabuhan Paduka! Saya membayar pajak ${k.level("market") * 15} koin per jam dari dagangan."),
                DialogLine("Saya terima pembayaran dalam hex saja: 0xFF koin untuk sepotong roti. Bercanda, Paduka!"),
            )
            NpcRole.FISHERMAN -> listOf(
                DialogLine(
                    if (k.level("harbor") == 0) "Sungai ini penuh ikan, Paduka. Kalau suatu saat ada pelabuhan, kita bisa berdagang ke negeri seberang."
                    else "Pelabuhan membuat perahu kami bisa berlayar jauh! Kemarin saya lihat bayangan kraken... semoga hanya mimpi.",
                ),
                DialogLine("Memancing butuh kesabaran, seperti debugging. Tunggu, amati, lalu tarik di saat yang tepat!"),
            )
            NpcRole.OFFICIAL -> listOf(
                DialogLine("Paduka telah memimpin ${tier.name} ini dengan bijak. Penduduk ${KingdomRules.population(k)} jiwa, ${k.buildings.values.sum()} level bangunan."),
                DialogLine(
                    KingdomRules.nextTier(tier)?.let { "Dewan istana menanti: capai Level ${it.minLevel} dan wilayah ini akan diakui sebagai ${it.name}!" }
                        ?: "Kekaisaran Paduka tak tertandingi. Para sejarawan akan menulis namamu.",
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
            out += DialogLine("Selamat datang, Paduka! Saya Mpu Logika, penasihatmu. Ini ${k.name}, masih sebuah ${tier.name}.")
            out += DialogLine("Setiap soal yang kau jawab dan materi yang kau selesaikan memberi KOIN. Pakai koin untuk membangun rumah, ladang, dan jalan.")
            out += DialogLine("Semakin banyak XP, desamu naik tahap: Desa → Kota Kecil → Kota → Kerajaan → Kekaisaran.")
            out += DialogLine("Hati-hati: kadang musuh datang, bahkan naga! Kalahkan mereka dengan menjawab soal. Sekarang, mulailah dengan membangun Rumah Warga.")
        } else {
            out += DialogLine(tier.blurb)
            out += DialogLine(
                next?.let { "Tahap berikutnya, ${it.name}, terbuka di Level ${it.minLevel}. Selesaikan pelajaran untuk mengumpulkan XP!" }
                    ?: "Paduka sudah mencapai puncak kekuasaan. Teruslah belajar agar kekaisaran tetap jaya!",
            )
            if (KingdomRules.pendingIncome(k, nowMillis) >= 20) out += DialogLine("Pajak sudah menumpuk. Ketuk tombol \"Kumpulkan\" agar kas bertambah.")
            if (k.activeEvent != null) out += DialogLine("Musuh sedang menyerang! Tekan tombol \"Lawan\" dan jawab soal dengan benar. Setiap jawaban benar melukai musuh.")
        }
        return out
    }
}
