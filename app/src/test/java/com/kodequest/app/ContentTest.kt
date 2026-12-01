package com.kodequest.app

import com.kodequest.app.data.Block
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.content.Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    private val lessons = Catalog.tracks.flatMap { it.lessons }

    @Test fun allFourTracksPresent() {
        assertEquals(TrackId.entries.toSet(), Catalog.tracks.map { it.id }.toSet())
        Catalog.tracks.forEach { assertTrue("${it.title} butuh >= 5 pelajaran", it.lessons.size >= 5) }
    }

    @Test fun lessonIdsUnique() {
        assertEquals(lessons.size, lessons.map { it.id }.toSet().size)
    }

    @Test fun everyLessonIsComplete() {
        lessons.forEach { l ->
            assertTrue("${l.id}: materi", l.blocks.count { it is Block.Paragraph || it is Block.Code } >= 2)
            assertTrue("${l.id}: minimal 4 tantangan", l.challenges.size >= 4)
            assertTrue("${l.id}: ada kuis", l.challenges.any { !it.isPractice })
            assertTrue("${l.id}: ada praktik", l.challenges.any { it.isPractice })
            assertTrue("${l.id}: catatan cyber", l.cyber != null && l.cyber!!.blue.isNotEmpty() && l.cyber!!.red.isNotEmpty())
            assertTrue("${l.id}: sumber", l.sources.isNotEmpty())
        }
    }

    @Test fun videoIdsLookValid() {
        lessons.flatMap { it.videos }.forEach { v ->
            assertTrue("ID YouTube tidak valid: ${v.youtubeId}", Regex("^[A-Za-z0-9_-]{11}$").matches(v.youtubeId))
        }
        Catalog.tracks.forEach { t -> assertTrue("${t.title} butuh video", t.lessons.any { it.videos.isNotEmpty() }) }
    }

    @Test fun challengesWellFormed() {
        lessons.flatMap { it.challenges }.forEach { c ->
            when (c) {
                is Challenge.MultipleChoice -> assertTrue(c.options.size >= 2)
                is Challenge.FillBlank -> assertTrue(c.code.contains("___"))
                is Challenge.TypeAnswer -> assertTrue(c.accepted.isNotEmpty())
                is Challenge.Arrange -> assertTrue(c.lines.size >= 2)
                is Challenge.TrueFalse -> Unit
            }
        }
    }
}
