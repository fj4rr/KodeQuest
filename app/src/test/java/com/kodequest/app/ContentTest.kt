package com.kodequest.app

import com.kodequest.app.data.Block
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.Lang
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.content.Catalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {
    // Check both languages.
    private val lessons = Lang.entries.flatMap { l -> Catalog.tracksFor(l).flatMap { it.lessons } }

    @Test fun allFourTracksPresent() {
        assertEquals(TrackId.entries.toSet(), Catalog.tracks.map { it.id }.toSet())
        Lang.entries.flatMap { Catalog.tracksFor(it) }.forEach { assertTrue("${it.title} butuh >= 5 pelajaran", it.lessons.size >= 5) }
    }

    @Test fun lessonIdsUnique() {
        Lang.entries.forEach { l ->
            val ls = Catalog.tracksFor(l).flatMap { it.lessons }
            assertEquals(ls.size, ls.map { it.id }.toSet().size)
        }
    }

    /** The English content must mirror the Indonesian one: same lessons, same challenges, same answers. */
    @Test fun englishMirrorsIndonesian() {
        val id = Catalog.tracksFor(Lang.ID)
        val en = Catalog.tracksFor(Lang.EN)
        assertEquals(id.map { it.id }, en.map { it.id })
        id.zip(en).forEach { (a, b) ->
            assertEquals(a.lessons.map { it.id }, b.lessons.map { it.id })
            a.lessons.zip(b.lessons).forEach { (la, lb) ->
                assertEquals("${la.id}: challenge count", la.challenges.size, lb.challenges.size)
                assertEquals("${la.id}: videos", la.videos.map { it.youtubeId }, lb.videos.map { it.youtubeId })
                assertEquals("${la.id}: visuals", la.blocks.filterIsInstance<Block.Visual>(), lb.blocks.filterIsInstance<Block.Visual>())
                la.challenges.zip(lb.challenges).forEachIndexed { i, (ca, cb) ->
                    val tag = "${la.id} #$i"
                    assertEquals("$tag type", ca::class, cb::class)
                    when (ca) {
                        is Challenge.MultipleChoice -> assertEquals(tag, ca.correct, (cb as Challenge.MultipleChoice).correct)
                        is Challenge.TrueFalse -> assertEquals(tag, ca.answer, (cb as Challenge.TrueFalse).answer)
                        is Challenge.FillBlank -> assertEquals(tag, ca.correct, (cb as Challenge.FillBlank).correct)
                        is Challenge.Arrange -> assertEquals(tag, ca.lines.size, (cb as Challenge.Arrange).lines.size)
                        is Challenge.TypeAnswer -> Unit
                    }
                }
            }
        }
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
