package com.kodequest.app.audio

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.pow
import kotlin.random.Random

/** Efek suara game. */
enum class Sfx { CLICK, COIN, CORRECT, WRONG, BUILD, LEVEL_UP, HIT, HURT, ROAR, VICTORY, DEFEAT, TALK }

/** Musik latar. */
enum class MusicTrack { KINGDOM, BATTLE }

/** Antarmuka audio yang dipakai UI. Implementasi Android ada di platform/. */
interface GameAudio {
    fun play(sfx: Sfx)
    fun music(track: MusicTrack?)
    fun setEnabled(sfx: Boolean, music: Boolean)
}

object NoAudio : GameAudio {
    override fun play(sfx: Sfx) {}
    override fun music(track: MusicTrack?) {}
    override fun setEnabled(sfx: Boolean, music: Boolean) {}
}

/**
 * Synthesizer chiptune mini: semua suara dibuat dari gelombang square/triangle/noise,
 * jadi tidak ada file audio yang perlu dilisensikan. Musik adalah komposisi orisinal
 * bernuansa abad pertengahan (mode Dorian & minor).
 */
object Chiptune {
    const val RATE = 22050

    enum class Wave { SQUARE, PULSE25, PULSE12, TRIANGLE, NOISE }

    fun freq(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    class Mix(seconds: Double) {
        val data = FloatArray((seconds * RATE).toInt() + 1)

        fun tone(
            start: Double, dur: Double, f0: Double, f1: Double = f0, wave: Wave = Wave.PULSE25,
            vol: Float = 0.3f, attack: Double = 0.004, release: Double = 0.04, decay: Double = 0.0, seed: Int = 1,
        ) {
            val s0 = (start * RATE).toInt()
            val n = (dur * RATE).toInt()
            var phase = 0.0
            val rnd = Random(seed)
            var noiseVal = 0f
            var noiseCounter = 0.0
            for (i in 0 until n) {
                val idx = s0 + i
                if (idx !in data.indices) break
                val t = i.toDouble() / RATE
                val f = f0 + (f1 - f0) * (i.toDouble() / n)
                phase = (phase + f / RATE) % 1.0
                val v = when (wave) {
                    Wave.SQUARE -> if (phase < 0.5) 1f else -1f
                    Wave.PULSE25 -> if (phase < 0.25) 1f else -1f
                    Wave.PULSE12 -> if (phase < 0.125) 1f else -1f
                    Wave.TRIANGLE -> (4 * abs(phase - 0.5) - 1).toFloat()
                    Wave.NOISE -> {
                        noiseCounter += f / RATE
                        if (noiseCounter >= 1.0) { noiseCounter -= 1.0; noiseVal = rnd.nextFloat() * 2 - 1 }
                        noiseVal
                    }
                }
                var env = 1.0
                if (t < attack) env = t / attack
                val remain = dur - t
                if (remain < release) env *= (remain / release).coerceAtLeast(0.0)
                if (decay > 0) env *= exp(-t / decay)
                data[idx] += (v * vol * env).toFloat()
            }
        }

        fun toPcm(): ShortArray = ShortArray(data.size) { i ->
            (data[i].coerceIn(-1f, 1f) * 32000).toInt().toShort()
        }
    }

    // ----------------------------------------------------------------- SFX

    fun sfx(s: Sfx): ShortArray = when (s) {
        Sfx.CLICK -> Mix(0.05).apply { tone(0.0, 0.03, 1200.0, vol = 0.18f) }
        Sfx.TALK -> Mix(0.04).apply { tone(0.0, 0.025, 720.0, 680.0, Wave.PULSE12, vol = 0.12f, release = 0.01) }
        Sfx.COIN -> Mix(0.26).apply {
            tone(0.0, 0.06, freq(83), vol = 0.22f)
            tone(0.06, 0.18, freq(88), vol = 0.22f, decay = 0.1)
        }
        Sfx.CORRECT -> Mix(0.3).apply {
            listOf(72, 76, 79, 84).forEachIndexed { i, m -> tone(i * 0.05, 0.1, freq(m), vol = 0.2f, decay = 0.12) }
        }
        Sfx.WRONG -> Mix(0.32).apply {
            tone(0.0, 0.13, freq(52), wave = Wave.SQUARE, vol = 0.2f)
            tone(0.14, 0.18, freq(47), freq(45), Wave.SQUARE, vol = 0.2f)
        }
        Sfx.BUILD -> Mix(0.7).apply {
            for (i in 0..2) {
                tone(i * 0.16, 0.06, 3000.0, wave = Wave.NOISE, vol = 0.35f, decay = 0.02, seed = i + 3)
                tone(i * 0.16, 0.08, 180.0, 120.0, Wave.TRIANGLE, vol = 0.4f, decay = 0.04)
            }
            tone(0.5, 0.18, freq(72), vol = 0.15f); tone(0.5, 0.18, freq(79), vol = 0.12f)
        }
        Sfx.LEVEL_UP -> Mix(0.9).apply {
            listOf(60, 64, 67, 72, 76, 79, 84).forEachIndexed { i, m -> tone(i * 0.07, 0.14, freq(m), vol = 0.2f) }
            tone(0.49, 0.4, freq(84), wave = Wave.PULSE12, vol = 0.15f, decay = 0.3)
        }
        Sfx.HIT -> Mix(0.25).apply {
            tone(0.0, 0.12, 4000.0, wave = Wave.NOISE, vol = 0.4f, decay = 0.04, seed = 7)
            tone(0.0, 0.15, 600.0, 150.0, Wave.SQUARE, vol = 0.2f, decay = 0.06)
        }
        Sfx.HURT -> Mix(0.4).apply {
            tone(0.0, 0.3, 900.0, wave = Wave.NOISE, vol = 0.35f, decay = 0.12, seed = 11)
            tone(0.0, 0.3, 140.0, 70.0, Wave.TRIANGLE, vol = 0.45f)
        }
        Sfx.ROAR -> Mix(1.0).apply {
            tone(0.0, 0.9, 500.0, 180.0, Wave.NOISE, vol = 0.4f, attack = 0.15, release = 0.3, seed = 21)
            tone(0.0, 0.9, 90.0, 55.0, Wave.SQUARE, vol = 0.18f, attack = 0.1, release = 0.3)
        }
        Sfx.VICTORY -> Mix(1.4).apply {
            val notes = listOf(67 to 0.12, 67 to 0.12, 67 to 0.12, 72 to 0.6)
            var t = 0.0
            notes.forEach { (m, d) -> tone(t, d, freq(m), vol = 0.22f); tone(t, d, freq(m - 12), wave = Wave.TRIANGLE, vol = 0.3f); t += d + 0.02 }
            tone(t, 0.45, freq(76), vol = 0.18f, decay = 0.4); tone(t, 0.45, freq(79), wave = Wave.PULSE12, vol = 0.14f, decay = 0.4)
        }
        Sfx.DEFEAT -> Mix(1.4).apply {
            listOf(64, 63, 62, 61).forEachIndexed { i, m ->
                tone(i * 0.3, 0.32, freq(m), wave = Wave.SQUARE, vol = 0.16f)
                tone(i * 0.3, 0.32, freq(m - 24), wave = Wave.TRIANGLE, vol = 0.3f)
            }
        }
    }.toPcm()

    // ----------------------------------------------------------------- musik

    private data class Note(val midi: Int, val len: Int) // len dalam per-delapan ketuk; midi 0 = diam

    private val kingdomMelody = listOf(
        Note(74, 2), Note(69, 2), Note(74, 1), Note(76, 1), Note(77, 1), Note(76, 1),
        Note(74, 2), Note(72, 2), Note(69, 4),
        Note(67, 2), Note(69, 1), Note(72, 1), Note(74, 2), Note(72, 1), Note(69, 1),
        Note(67, 2), Note(65, 2), Note(64, 4),
        Note(62, 2), Note(65, 2), Note(69, 2), Note(67, 1), Note(65, 1),
        Note(64, 2), Note(67, 2), Note(72, 4),
        Note(71, 2), Note(72, 1), Note(74, 1), Note(76, 2), Note(72, 2),
        Note(74, 6), Note(0, 2),
    )
    private val kingdomRoots = listOf(50, 48, 43, 45, 50, 48, 43, 50)

    private val battleMelody = listOf(
        Note(69, 1), Note(69, 1), Note(72, 1), Note(69, 1), Note(76, 2), Note(74, 2),
        Note(72, 1), Note(71, 1), Note(69, 1), Note(71, 1), Note(72, 4),
        Note(69, 1), Note(69, 1), Note(72, 1), Note(69, 1), Note(77, 2), Note(76, 2),
        Note(74, 1), Note(72, 1), Note(71, 1), Note(68, 1), Note(69, 4),
    )
    private val battleRoots = listOf(45, 41, 45, 40)

    fun music(track: MusicTrack): ShortArray {
        val (melody, roots, bpm) = when (track) {
            MusicTrack.KINGDOM -> Triple(kingdomMelody, kingdomRoots, 96.0)
            MusicTrack.BATTLE -> Triple(battleMelody, battleRoots, 150.0)
        }
        val eighth = 60.0 / bpm / 2
        val bars = roots.size
        val mix = Mix(bars * 8 * eighth)
        // melodi (lute-ish pulse 25%) + gema oktaf lembut
        var t = 0.0
        melody.forEach { n ->
            val d = n.len * eighth
            if (n.midi > 0) {
                mix.tone(t, d * 0.95, freq(n.midi), wave = Wave.PULSE25, vol = 0.13f, decay = if (track == MusicTrack.KINGDOM) 0.5 else 0.3)
                mix.tone(t + eighth * 0.5, d * 0.9, freq(n.midi + 12), wave = Wave.PULSE12, vol = 0.035f, decay = 0.3)
            }
            t += d
        }
        // bass triangle & drum
        roots.forEachIndexed { bar, root ->
            val barStart = bar * 8 * eighth
            if (track == MusicTrack.KINGDOM) {
                for (q in 0 until 4) {
                    val m = if (q % 2 == 0) root else root + 7
                    mix.tone(barStart + q * 2 * eighth, 2 * eighth * 0.9, freq(m), wave = Wave.TRIANGLE, vol = 0.28f)
                    mix.tone(barStart + q * 2 * eighth, 0.04, 6000.0, wave = Wave.NOISE, vol = if (q == 0) 0.12f else 0.06f, decay = 0.02, seed = bar * 4 + q)
                }
                // drone kuinta ala bagpipe
                mix.tone(barStart, 8 * eighth, freq(root + 12), wave = Wave.TRIANGLE, vol = 0.06f, attack = 0.05, release = 0.05)
            } else {
                for (e in 0 until 8) {
                    val m = if (e % 2 == 0) root else root + 12
                    mix.tone(barStart + e * eighth, eighth * 0.85, freq(m), wave = Wave.TRIANGLE, vol = 0.3f)
                    if (e % 2 == 0) mix.tone(barStart + e * eighth, 0.05, if (e % 4 == 0) 200.0 else 5000.0, wave = Wave.NOISE, vol = 0.14f, decay = 0.03, seed = bar * 8 + e)
                }
            }
        }
        return mix.toPcm()
    }
}
