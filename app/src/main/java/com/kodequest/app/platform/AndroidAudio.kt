package com.kodequest.app.platform

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.kodequest.app.audio.Chiptune
import com.kodequest.app.audio.GameAudio
import com.kodequest.app.audio.MusicTrack
import com.kodequest.app.audio.Sfx
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

/**
 * Memutar suara hasil sintesis [Chiptune] lewat AudioTrack (tanpa file audio).
 * PCM dibuat di thread latar dan di-cache.
 */
class AndroidAudio : GameAudio {
    private val worker = Executors.newSingleThreadExecutor()
    private val sfxPcm = ConcurrentHashMap<Sfx, ShortArray>()
    private val musicPcm = ConcurrentHashMap<MusicTrack, ShortArray>()
    private val sfxTracks = ConcurrentHashMap<Sfx, AudioTrack>()
    @Volatile private var musicTrack: AudioTrack? = null
    @Volatile private var currentMusic: MusicTrack? = null
    @Volatile private var sfxOn = true
    @Volatile private var musicOn = true

    init {
        worker.execute {
            Sfx.entries.forEach { sfxPcm[it] = Chiptune.sfx(it) }
            MusicTrack.entries.forEach { musicPcm[it] = Chiptune.music(it) }
        }
    }

    private fun build(pcm: ShortArray, volume: Float): AudioTrack {
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(Chiptune.RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(pcm.size * 2)
            .build()
        track.write(pcm, 0, pcm.size)
        track.setVolume(volume)
        return track
    }

    override fun play(sfx: Sfx) {
        if (!sfxOn) return
        worker.execute {
            runCatching {
                val pcm = sfxPcm.getOrPut(sfx) { Chiptune.sfx(sfx) }
                val track = sfxTracks.getOrPut(sfx) { build(pcm, if (sfx == Sfx.TALK) 0.5f else 0.9f) }
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
                track.reloadStaticData()
                track.play()
            }
        }
    }

    override fun music(track: MusicTrack?) {
        currentMusic = track
        worker.execute { runCatching { applyMusic() } }
    }

    private fun applyMusic() {
        musicTrack?.let { it.stop(); it.release() }
        musicTrack = null
        val wanted = currentMusic ?: return
        if (!musicOn) return
        val pcm = musicPcm.getOrPut(wanted) { Chiptune.music(wanted) }
        musicTrack = build(pcm, 0.45f).apply {
            setLoopPoints(0, pcm.size, -1)
            play()
        }
    }

    override fun setEnabled(sfx: Boolean, music: Boolean) {
        val musicChanged = music != musicOn
        sfxOn = sfx
        musicOn = music
        if (musicChanged) worker.execute { runCatching { applyMusic() } }
    }

    fun pause() = worker.execute { runCatching { musicTrack?.pause() } }
    fun resume() = worker.execute { runCatching { musicTrack?.play() } }
}
