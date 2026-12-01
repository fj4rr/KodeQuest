package com.kodequest.app.data.content

import com.kodequest.app.data.Block
import com.kodequest.app.data.CalloutKind
import com.kodequest.app.data.Challenge
import com.kodequest.app.data.CyberNote
import com.kodequest.app.data.Lesson
import com.kodequest.app.data.Module
import com.kodequest.app.data.SourceRef
import com.kodequest.app.data.Video
import com.kodequest.app.data.VisualKind

/**
 * DSL kecil supaya materi mudah ditulis dan dicek oleh compiler.
 * Contoh:
 * ```
 * lesson("c-1", "Halo C", "Program pertama", 8) {
 *     h("Judul"); p("Paragraf dengan **tebal** dan `kode`")
 *     code("c", "int main(void) { return 0; }")
 *     mcq("Pertanyaan?", listOf("A", "B"), 1, "Karena ...")
 * }
 * ```
 */
@DslMarker
annotation class ContentDsl

@ContentDsl
class LessonBuilder(private val id: String, private val title: String, private val summary: String, private val minutes: Int) {
    private val blocks = mutableListOf<Block>()
    private val videos = mutableListOf<Video>()
    private val challenges = mutableListOf<Challenge>()
    private val sources = mutableListOf<SourceRef>()
    private var cyber: CyberNote? = null

    fun h(text: String) { blocks += Block.Heading(text) }
    fun p(text: String) { blocks += Block.Paragraph(text.trimIndent().replace("\n", " ")) }
    fun code(lang: String, code: String, caption: String? = null) { blocks += Block.Code(lang, code.trimIndent(), caption) }
    fun tip(text: String) { blocks += Block.Callout(CalloutKind.TIP, text) }
    fun warn(text: String) { blocks += Block.Callout(CalloutKind.WARNING, text) }
    fun info(text: String) { blocks += Block.Callout(CalloutKind.INFO, text) }
    fun fun_(text: String) { blocks += Block.Callout(CalloutKind.FUN, text) }
    fun bullets(vararg items: String) { blocks += Block.Bullets(items.toList()) }
    fun visual(kind: VisualKind) { blocks += Block.Visual(kind) }

    fun video(id: String, title: String, channel: String) { videos += Video(id, title, channel) }
    fun source(src: SourceRef) { sources += src }

    fun mcq(prompt: String, options: List<String>, correct: Int, why: String, code: String? = null) {
        challenges += Challenge.MultipleChoice(prompt, options, correct, why, code?.trimIndent(), isPractice = code != null)
    }
    fun tf(prompt: String, answer: Boolean, why: String) { challenges += Challenge.TrueFalse(prompt, answer, why) }
    fun output(prompt: String, code: String, vararg accepted: String, why: String) {
        challenges += Challenge.TypeAnswer(prompt, code.trimIndent(), accepted.toList(), why)
    }
    fun fill(prompt: String, code: String, options: List<String>, correct: Int, why: String) {
        challenges += Challenge.FillBlank(prompt, code.trimIndent(), options, correct, why)
    }
    fun arrange(prompt: String, vararg lines: String, why: String) {
        challenges += Challenge.Arrange(prompt, lines.toList(), why)
    }

    fun cyber(lab: String? = null, block: CyberBuilder.() -> Unit) {
        val b = CyberBuilder().apply(block)
        cyber = CyberNote(b.blue, b.red, lab)
    }

    fun build(): Lesson {
        require(challenges.isNotEmpty()) { "Lesson $id harus punya minimal 1 tantangan" }
        challenges.forEach { c ->
            when (c) {
                is Challenge.MultipleChoice -> require(c.correct in c.options.indices) { "$id: indeks jawaban salah" }
                is Challenge.FillBlank -> require(c.correct in c.options.indices && "___" in c.code) { "$id: fill blank salah" }
                is Challenge.Arrange -> require(c.lines.size >= 2 && c.lines.toSet().size == c.lines.size) { "$id: baris arrange harus unik" }
                else -> Unit
            }
        }
        return Lesson(id, title, summary, minutes, blocks.toList(), videos.toList(), challenges.toList(), cyber, sources.toList())
    }
}

@ContentDsl
class CyberBuilder {
    val blue = mutableListOf<String>()
    val red = mutableListOf<String>()
    fun blue(text: String) { blue += text }
    fun red(text: String) { red += text }
}

@ContentDsl
class ModuleBuilder(private val title: String) {
    private val lessons = mutableListOf<Lesson>()
    fun lesson(id: String, title: String, summary: String, minutes: Int, block: LessonBuilder.() -> Unit) {
        lessons += LessonBuilder(id, title, summary, minutes).apply(block).build()
    }
    fun build() = Module(title, lessons.toList())
}

fun module(title: String, block: ModuleBuilder.() -> Unit): Module = ModuleBuilder(title).apply(block).build()
