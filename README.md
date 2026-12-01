# KodeQuest 🧪

Aplikasi Android untuk belajar **C, Python, Rust, dan Assembly x86-64 / Reverse Engineering** dengan gaya game:
XP, level, streak harian, badge, combo, bintang, confetti, plus lab visual interaktif.
Setiap pelajaran punya bonus **aplikasi di cybersecurity** (🛡️ Blue Team dan ⚔️ Red Team).

## Isi versi 0.1 (MVP)

| Jalur | Pelajaran | Tantangan | Video |
|---|---|---|---|
| Bahasa C | 7 (hello → tipe → kontrol → fungsi → array/string → pointer → heap) | 38 | 3 |
| Python | 6 (dasar → tipe → kontrol → koleksi → fungsi/exception → Python untuk keamanan) | 32 | 2 |
| Rust | 5 (hello → tipe & kontrol → ownership → borrowing → enum/Option/Result) | 25 | 4 |
| Assembly & RE | 6 (biner/hex → register → flag & jump → stack/calling convention → toolkit RE → crackme & YARA) | 31 | 4 |

Tipe tantangan: pilihan ganda, benar/salah, tebak output (ketik), lengkapi kode, dan susun baris kode (Parsons).

**Lab visual (Canvas + animasi Compose):**
- 🧷 Pointer C: memori, alamat, panah pointer yang berpindah
- 🐍 Referensi objek Python: aliasing `b = a` vs `copy()`
- 🦀 Ownership Rust: move, borrow, error E0382, drop
- 🖥️ Simulator CPU x86-64: editor assembly, step/run, register, flag, stack (emulator ditulis sendiri, 30+ instruksi)
- 🔢 Bit, byte & hex: two's complement, overflow, XOR
- 💥 Buffer overflow: lihat input menimpa saved RBP & return address, toggle stack canary dan fungsi berbatas

**Gamifikasi:** XP per jawaban + bonus combo, bonus lulus & sempurna, level dengan pangkat (Newbie → Cyber Sage),
streak harian, target XP harian, grafik 7 hari, 16 badge, bintang 1–3 per pelajaran, pelajaran terbuka berurutan.

## Arsitektur

```
app/src/main/java/com/kodequest/app/
├── MainActivity.kt            # entry point Android
├── platform/                  # SATU-SATUNYA kode khusus Android
│   ├── Platform.kt            # BackHandler + pemutar YouTube (android-youtube-player)
│   └── DataStoreProgressStore.kt
├── data/
│   ├── Model.kt               # Track, Module, Lesson, Block, Challenge, CyberNote
│   ├── Progress.kt            # progres pemain (JSON) + interface ProgressStore
│   └── content/               # materi dalam DSL Kotlin (dicek compiler)
│       ├── Dsl.kt  Sources.kt  Catalog.kt
│       └── CTrack.kt  PythonTrack.kt  RustTrack.kt  AsmTrack.kt
├── game/Gamification.kt       # aturan XP, level, streak, badge (pure Kotlin, dites)
├── viz/X86Emulator.kt         # emulator x86-64 mini (pure Kotlin, dites)
└── ui/
    ├── App.kt                 # navigasi + bottom bar + toast event
    ├── AppController.kt       # state & aksi (tanpa dependensi Android)
    ├── theme/  components/    # tema neon, code highlighter, XP bar, confetti, binary rain, api streak
    ├── screens/               # Home, Track (peta jalur), Lesson, Challenge, Profile, Labs, About
    └── viz/                   # visualisasi interaktif
```

Prinsip: logika & konten tidak bergantung ke Android, sehingga bisa diuji di JVM biasa dan mudah dipindah ke
Compose Multiplatform (iOS/desktop) nanti.

### Menambah materi

```kotlin
lesson("py-new", "Judul", "Ringkasan", minutes = 10) {
    h("Subjudul"); p("Paragraf dengan **tebal** dan `kode`.")
    code("python", """print("hai")""")
    visual(VisualKind.BINARY)
    video("ID_YOUTUBE_11", "Judul video", "Channel")
    mcq("Pertanyaan?", listOf("A", "B"), correct = 1, why = "Penjelasan")
    output("Apa output-nya?", "print(1+1)", "2", why = "...")
    cyber { blue("..."); red("...") }
    source(Sources.PY_TUTORIAL)
}
```
`ContentTest` otomatis memastikan setiap pelajaran punya materi, ≥4 tantangan (kuis + praktik), catatan cyber, dan sumber.

## Build

Butuh Android Studio (Ladybug atau lebih baru) / JDK 17 + Android SDK 35.

```bash
./gradlew testDebugUnitTest   # unit test
./gradlew assembleDebug       # APK di app/build/outputs/apk/debug/
```

Atau push ke GitHub: workflow `.github/workflows/android.yml` otomatis menjalankan test dan mengunggah APK debug sebagai artifact.

Stack: Kotlin 2.1, AGP 8.7, Jetpack Compose (BOM 2024.12), Material 3, DataStore, kotlinx.serialization, minSdk 26.

## Lisensi

- Kode: MIT (`LICENSE`)
- Materi: CC BY-SA 4.0, adaptasi dari sumber terbuka (`CONTENT_LICENSE.md`)
- Video: disematkan dari YouTube, hak cipta milik kreatornya

## Etika

Konten red team bersifat edukatif. Praktikkan hanya pada sistem milikmu, lab/CTF resmi
(picoCTF, TryHackMe, HackTheBox, OverTheWire, pwn.college), atau dengan izin tertulis.

## Roadmap

- Lebih banyak pelajaran: C (struct lanjutan, file I/O, format string bug), Python (OOP, async, scapy), Rust (trait, generics, concurrency, unsafe), RE (ELF/PE format, anti-debug, unpacking)
- Code runner online (misalnya Piston API) untuk menjalankan kode sungguhan
- Spaced repetition untuk soal yang salah, notifikasi pengingat streak
- Mode gelap/terang, leaderboard, sinkronisasi cloud
