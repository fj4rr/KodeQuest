package com.kodequest.app.data

/** Empat jalur belajar utama. */
enum class TrackId { C, PYTHON, RUST, ASM }

/** Jenis visualisasi interaktif yang bisa disisipkan di materi atau dibuka di Lab. */
enum class VisualKind(private val titleId: String, private val subtitleId: String, private val titleEn: String, private val subtitleEn: String) {
    POINTER("Visualisasi Pointer C", "Lihat memori, alamat, dan panah pointer bergerak", "C Pointer Visualizer", "See memory, addresses, and pointer arrows move"),
    PY_REFERENCES("Referensi Objek Python", "Nama, objek, dan aliasing list", "Python Object References", "Names, objects, and list aliasing"),
    RUST_OWNERSHIP("Ownership & Borrowing Rust", "Move, borrow, dan drop di stack vs heap", "Rust Ownership & Borrowing", "Move, borrow, and drop on stack vs heap"),
    X86_CPU("Simulator CPU x86-64", "Jalankan instruksi assembly langkah demi langkah", "x86-64 CPU Simulator", "Run assembly instructions step by step"),
    BINARY("Bit, Byte & Hex", "Balik bit dan lihat desimal, hex, ASCII, two's complement", "Bits, Bytes & Hex", "Flip bits and see decimal, hex, ASCII, two's complement"),
    STACK_OVERFLOW("Buffer Overflow & Canary", "Lihat bagaimana input berlebih menimpa return address", "Buffer Overflow & Canary", "Watch oversized input overwrite the return address");

    val title: String get() = tr(titleId, titleEn)
    val subtitle: String get() = tr(subtitleId, subtitleEn)
}

data class SourceRef(val title: String, val url: String, val license: String)

data class Video(val youtubeId: String, val title: String, val channel: String)

enum class CalloutKind { TIP, WARNING, INFO, FUN }

sealed interface Block {
    data class Heading(val text: String) : Block
    data class Paragraph(val text: String) : Block
    data class Code(val lang: String, val code: String, val caption: String? = null) : Block
    data class Callout(val kind: CalloutKind, val text: String) : Block
    data class Bullets(val items: List<String>) : Block
    data class Visual(val kind: VisualKind) : Block
}

/** Satu item tantangan: kuis (teori) atau praktik (kode). */
sealed interface Challenge {
    val prompt: String
    val explanation: String
    val isPractice: Boolean

    data class MultipleChoice(
        override val prompt: String,
        val options: List<String>,
        val correct: Int,
        override val explanation: String,
        val code: String? = null,
        override val isPractice: Boolean = false,
    ) : Challenge

    data class TrueFalse(
        override val prompt: String,
        val answer: Boolean,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = false
    }

    /** Prediksi output: ketik jawaban persis. */
    data class TypeAnswer(
        override val prompt: String,
        val code: String,
        val accepted: List<String>,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }

    /** Isi bagian kosong `___` pada kode dengan memilih token. */
    data class FillBlank(
        override val prompt: String,
        val code: String,
        val options: List<String>,
        val correct: Int,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }

    /** Parsons problem: susun baris kode ke urutan yang benar. */
    data class Arrange(
        override val prompt: String,
        val lines: List<String>,
        override val explanation: String,
    ) : Challenge {
        override val isPractice: Boolean get() = true
    }
}

/** Aplikasi materi di dunia keamanan siber (tambahan). */
data class CyberNote(
    val blue: List<String>,
    val red: List<String>,
    val lab: String? = null,
)

data class Lesson(
    val id: String,
    val title: String,
    val summary: String,
    val minutes: Int,
    val blocks: List<Block>,
    val videos: List<Video>,
    val challenges: List<Challenge>,
    val cyber: CyberNote?,
    val sources: List<SourceRef>,
)

data class Module(val title: String, val lessons: List<Lesson>)

data class Track(
    val id: TrackId,
    val title: String,
    val tagline: String,
    val description: String,
    val icon: String,
    val modules: List<Module>,
    val sources: List<SourceRef>,
) {
    val lessons: List<Lesson> get() = modules.flatMap { it.lessons }
}
