package com.kodequest.app.game

import com.kodequest.app.data.Challenge
import kotlin.random.Random

/**
 * Builds one lesson attempt from the lesson's question bank, so a retry doesn't replay the exact same quiz:
 * questions are drawn at random (keeping a mix of quiz and practice), their order is shuffled, and the
 * options of multiple-choice and fill-in questions are shuffled too.
 */
object QuizDeck {
    const val SESSION_SIZE = 8

    fun build(pool: List<Challenge>, rnd: Random = Random.Default, size: Int = SESSION_SIZE): List<Challenge> {
        val shuffled = pool.shuffled(rnd)
        val picked = if (shuffled.size <= size) shuffled else {
            val quiz = shuffled.filter { !it.isPractice }
            val practice = shuffled.filter { it.isPractice }
            val q = quiz.take(maxOf(size / 2, size - practice.size))
            (q + practice.take(size - q.size)).shuffled(rnd)
        }
        return picked.map { shuffleOptions(it, rnd) }
    }

    fun shuffleOptions(c: Challenge, rnd: Random): Challenge = when (c) {
        is Challenge.MultipleChoice -> {
            val order = c.options.indices.shuffled(rnd)
            c.copy(options = order.map { c.options[it] }, correct = order.indexOf(c.correct))
        }
        is Challenge.FillBlank -> {
            val order = c.options.indices.shuffled(rnd)
            c.copy(options = order.map { c.options[it] }, correct = order.indexOf(c.correct))
        }
        else -> c
    }
}
