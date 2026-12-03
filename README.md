# KodeQuest 🧪🏰

So basically this is an Android app for learning **C, Python, Rust, and x86-64 Assembly / Reverse Engineering**, except it's a game. You get XP, levels, streaks, badges, combos, stars, confetti. Then on top of that you're also running a tiny pixel-art kingdom that only grows if you actually study. No studying = sad village. Your call.

Every lesson also has a little **cybersecurity bonus** section (🛡️ blue team + ⚔️ red team), just as extra flavor.

## 📲 Just want the APK?

Grab it here: **[Latest release](https://github.com/fj4rr/KodeQuest/releases/latest)**

Download `KodeQuest-vX.Y.Z.apk` on your phone, allow "install from unknown sources", done. Needs Android 8.0+.
It's signed with a debug key, so Play Protect might side-eye it a bit. That's fine, it's not malware, I promise 😅

## What's inside

### The learning stuff

| Track | Lessons | Challenges | Videos |
|---|---|---|---|
| C | 9 (hello → types → control flow → functions → arrays/strings → pointers → heap → structs & file I/O → format string bugs) | 93 | 2 |
| Python | 8 (basics → types → control flow → collections → functions/exceptions → Python for security → classes/OOP → async) | 82 | 1 |
| Rust | 7 (hello → types & control → ownership → borrowing → enum/Option/Result → traits & generics → threads/Arc/Mutex) | 70 | 2 |
| Assembly & RE | 8 (binary/hex → registers → flags & jumps → stack/calling convention → RE toolkit → crackmes & YARA → ELF & PE → anti-debug & unpacking) | 81 | 4 |

Each attempt draws 8 random questions from the lesson's bank and shuffles the answer options, so retries aren't the same quiz every time. Challenge types: multiple choice, true/false, guess-the-output (you type it), fill in the code, and drag-the-lines-into-order (Parsons puzzles).

Reading material is adapted from open-source stuff (properly credited, see licenses below), and short YouTube videos play right inside the app (with fullscreen).

### Interactive labs (the fun part)

- 🧷 **C pointers**: see memory, addresses, and pointer arrows moving around
- 🐍 **Python references**: why `b = a` bites you vs `copy()`
- 🦀 **Rust ownership**: move, borrow, the infamous E0382, drop
- 🖥️ **x86-64 CPU simulator**: write asm, step/run it, watch registers, flags and the stack (the emulator is hand-written, 30+ instructions)
- 🔢 **Bits, bytes & hex**: two's complement, overflow, XOR tricks
- 💥 **Buffer overflow**: watch your input stomp over saved RBP and the return address, then flip on a stack canary and feel safe again

### Gamification

XP per answer + combo bonus, pass/perfect bonuses, levels with ranks (Newbie → Cyber Sage), daily streaks, daily XP goal, a 7-day chart, a bunch of badges, 1–3 stars per lesson, and lessons unlock in order so you can't skip ahead (nice try).

## 🏰 Kingdom Mode (v0.2)

Yeah so I merged a ruler sim into it. All pixel art.

- **Coins** from correct answers (+2), finishing lessons (+15), perfect runs (+10), opening labs/videos/cyber notes (+3), plus taxes & harvest that pile up every hour (up to 12h, just tap *Collect*).
- **Your land grows with your XP level:** Tiny Village (Lv1) → Village (Lv3) → Small Town (Lv5) → Town (Lv8) → Kingdom (Lv12) → Empire (Lv16). Each tier unlocks new buildings and higher upgrade caps.
- **11 buildings:** houses, farms, roads, walls, library (more study coins), market, archer tower, hacker academy (more coins per answer), blacksmith, castle, harbor. They all show up on the map with a little "pop" when built.
- **Daily events:** bandits, a riddle wizard, a **red dragon**, ransomware (lol), golems, a kraken, and an **Ancient Dragon** boss every time you level up a tier. You fight by answering questions from lessons you've already done. Right answer = arrow to the face. Wrong answer = your village takes a hit. More defense = more hearts.
- **10 NPCs who talk to you** (typewriter text + little blip sounds): the Advisor (tutorial guy), villager, farmer, blacksmith, treasurer, guard, librarian, merchant, fisherman, and the royal official. They react to how your kingdom is doing and sneak in coding facts.
- **Medieval chiptune audio:** kingdom music (D Dorian, lute-ish + bagpipe drone vibes), battle music, and 12 sound effects. All synthesized in code (`audio/Chiptune.kt`) through AudioTrack, zero audio files, so zero license headaches. You can mute it from the HUD.
- **Original pixel art** (`ui/pixel/Sprites.kt`), literally drawn as text and stuck to one palette (Sweetie 16) so it all looks consistent. Easy to swap for a CC0 pack (like Kenney Tiny Town) if you want.

> 🌐 The app speaks **English and Indonesian**. It follows your phone's language on first launch, and you can switch any time in the Progress tab. Your progress carries over.

## How the code is laid out

```
app/src/main/java/com/kodequest/app/
├── MainActivity.kt            # Android entry point
├── platform/                  # the ONLY Android-specific code
│   ├── Platform.kt            # BackHandler + YouTube player (android-youtube-player)
│   ├── AndroidAudio.kt        # AudioTrack player for the chiptunes
│   └── DataStoreProgressStore.kt
├── data/
│   ├── Model.kt               # Track, Module, Lesson, Block, Challenge, CyberNote
│   ├── Progress.kt            # player progress (JSON) + ProgressStore interface
│   └── content/               # lessons written in a Kotlin DSL (compiler-checked!)
│       ├── Dsl.kt  Sources.kt  Catalog.kt
│       └── CTrack.kt  PythonTrack.kt  RustTrack.kt  AsmTrack.kt
├── game/Gamification.kt       # XP, levels, streaks, badges (pure Kotlin, tested)
├── game/Kingdom.kt            # economy, buildings, tiers, events & battles (pure Kotlin, tested)
├── game/Npc.kt                # NPCs & their dialog
├── audio/Chiptune.kt          # music & SFX synth
├── viz/X86Emulator.kt         # mini x86-64 emulator (pure Kotlin, tested)
└── ui/
    ├── App.kt                 # navigation + bottom bar + toasts
    ├── AppController.kt       # state & actions (no Android deps)
    ├── theme/  components/    # neon theme, code highlighter, XP bar, confetti, binary rain, streak fire
    ├── screens/               # Home, Track map, Lesson, Challenge, Profile, Labs, About
    ├── pixel/                 # pixel art sprite engine + sprites
    ├── kingdom/               # kingdom map, shop, dialogs, battle screen
    └── viz/                   # the interactive visualizations
```

The idea: logic and content don't touch Android at all, so they're testable on plain JVM and could move to Compose Multiplatform (iOS/desktop) someday.

### Adding a lesson

It's pretty chill:

```kotlin
lesson("py-new", "Title", "Summary", minutes = 10) {
    h("Subheading"); p("Paragraph with **bold** and `code`.")
    code("python", """print("hi")""")
    visual(VisualKind.BINARY)
    video("YOUTUBE_ID_11", "Video title", "Channel")
    mcq("Question?", listOf("A", "B"), correct = 1, why = "Explanation")
    output("What does it print?", "print(1+1)", "2", why = "...")
    cyber { blue("..."); red("...") }
    source(Sources.PY_TUTORIAL)
}
```

`ContentTest` yells at you if a lesson is missing material, has fewer than 4 challenges, has no cyber note, or has no source.

## Building it yourself

You need Android Studio (Ladybug or newer) or JDK 17 + Android SDK 35.

```bash
./gradlew testDebugUnitTest   # run the tests
./gradlew assembleDebug       # APK lands in app/build/outputs/apk/debug/
```

Or don't build anything locally:

- Every push to `main` runs **Build APK** in GitHub Actions and uploads the debug APK as an artifact.
- Want a proper release? Go to **Actions → Release APK → Run workflow**, type a tag like `v0.3.0`, and it'll test, build, and publish a GitHub Release with the APK attached. Pushing a `v*` tag does the same.

Stack: Kotlin 2.1, AGP 8.7, Jetpack Compose (BOM 2024.12), Material 3, DataStore, kotlinx.serialization, minSdk 26.

## Licenses

- Code: MIT (`LICENSE`)
- Lesson content: CC BY-SA 4.0, adapted from open sources (`CONTENT_LICENSE.md`)
- Sprites & audio: original, MIT
- Videos: embedded from YouTube, copyright belongs to their creators

## Ethics (please read this one)

The red team stuff is for learning. Only try it on your own machines, legit labs/CTFs (picoCTF, TryHackMe, HackTheBox, OverTheWire, pwn.college), or with written permission. Don't be that person.

## Stuff I want to add later

- Even more lessons: Python scapy deep-dive, Rust unsafe & FFI, Windows internals for RE
- An online code runner (maybe Piston API) so you can run real code
- Spaced repetition for questions you got wrong, streak reminder notifications
- Dark/light mode toggle, leaderboard, cloud sync
