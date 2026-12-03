package com.kodequest.app.data.content

import com.kodequest.app.data.I18n
import com.kodequest.app.data.Lang
import com.kodequest.app.data.Lesson
import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId

object Catalog {
    private val tracksId: List<Track> by lazy { listOf(CTrack, PythonTrack, RustTrack, AsmTrack).map { enrich(it, en = false) } }
    private val tracksEn: List<Track> by lazy { listOf(CTrackEn, PythonTrackEn, RustTrackEn, AsmTrackEn).map { enrich(it, en = true) } }

    /** Adds the extra question bank to every lesson and the advanced module to the end of the track. */
    private fun enrich(t: Track, en: Boolean): Track = t.copy(
        modules = (t.modules + NewLessons.module(t.id, en)).map { m ->
            m.copy(lessons = m.lessons.map { l -> l.copy(challenges = l.challenges + Bank.extras(l.id, en)) })
        },
    )

    /** Tracks in the current app language. */
    val tracks: List<Track> get() = tracksFor(I18n.lang)

    fun tracksFor(lang: Lang): List<Track> = if (lang == Lang.EN) tracksEn else tracksId

    fun track(id: TrackId): Track = tracks.first { it.id == id }

    fun lesson(id: String): Pair<Track, Lesson>? {
        for (t in tracks) t.lessons.firstOrNull { it.id == id }?.let { return t to it }
        return null
    }

    /** Pelajaran terbuka jika pelajaran sebelumnya di jalur yang sama sudah selesai. */
    fun isUnlocked(track: Track, lessonId: String, completed: Set<String>): Boolean {
        val idx = track.lessons.indexOfFirst { it.id == lessonId }
        return idx <= 0 || track.lessons[idx - 1].id in completed
    }

    fun nextLesson(track: Track, completed: Set<String>): Lesson? = track.lessons.firstOrNull { it.id !in completed }

    val totalLessons: Int get() = tracks.sumOf { it.lessons.size }
}
