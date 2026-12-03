package com.kodequest.app

import com.kodequest.app.data.Challenge
import com.kodequest.app.data.Lang
import com.kodequest.app.data.content.Bank
import com.kodequest.app.data.content.Catalog
import com.kodequest.app.game.QuizDeck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizDeckTest {
    private val lessons = Lang.entries.flatMap { l -> Catalog.tracksFor(l).flatMap { it.lessons } }

    @Test fun everyLessonHasABigEnoughBank() {
        lessons.forEach { assertTrue("${it.id}: bank ${it.challenges.size}", it.challenges.size > QuizDeck.SESSION_SIZE) }
    }

    @Test fun bankOnlyTargetsRealLessons() {
        val ids = lessons.map { it.id }.toSet()
        Bank.lessonIds().forEach { assertTrue("bank for unknown lesson $it", it in ids) }
    }

    @Test fun deckKeepsAnswersCorrectAndMixesTypes() {
        lessons.forEach { l ->
            repeat(20) { seed ->
                val deck = QuizDeck.build(l.challenges, Random(seed))
                assertEquals(QuizDeck.SESSION_SIZE, deck.size)
                assertTrue("${l.id}: quiz in deck", deck.any { !it.isPractice })
                assertTrue("${l.id}: practice in deck", deck.any { it.isPractice })
                deck.forEach { c ->
                    when (c) {
                        is Challenge.MultipleChoice -> {
                            val orig = l.challenges.filterIsInstance<Challenge.MultipleChoice>().first { it.prompt == c.prompt && it.code == c.code }
                            assertEquals(orig.options[orig.correct], c.options[c.correct])
                            assertEquals(orig.options.toSet(), c.options.toSet())
                        }
                        is Challenge.FillBlank -> {
                            val orig = l.challenges.filterIsInstance<Challenge.FillBlank>().first { it.prompt == c.prompt && it.code == c.code }
                            assertEquals(orig.options[orig.correct], c.options[c.correct])
                        }
                        else -> assertTrue(c in l.challenges)
                    }
                }
            }
        }
    }

    @Test fun retriesDiffer() {
        val l = lessons.first()
        val decks = (0 until 10).map { QuizDeck.build(l.challenges, Random(it)).map { c -> c.prompt } }
        assertTrue(decks.toSet().size > 1)
    }
}
