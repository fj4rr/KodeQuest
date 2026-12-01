package com.kodequest.app.data.content

import com.kodequest.app.data.SourceRef

/**
 * Semua sumber terbuka yang menjadi dasar materi. Teks di aplikasi adalah adaptasi/ringkasan
 * berbahasa Indonesia yang ditulis ulang, dengan atribusi ke sumber aslinya.
 * Karena sebagian sumber berlisensi CC BY-SA, materi KodeQuest dirilis di bawah CC BY-SA 4.0.
 */
object Sources {
    val PY_TUTORIAL = SourceRef(
        "The Python Tutorial (docs.python.org)",
        "https://docs.python.org/3/tutorial/",
        "PSF License / Zero-Clause BSD (contoh kode)",
    )
    val THINK_PYTHON = SourceRef(
        "Think Python 3e — Allen B. Downey",
        "https://allendowney.github.io/ThinkPython/",
        "CC BY-NC-SA 4.0",
    )
    val WIKIBOOKS_C = SourceRef(
        "Wikibooks: C Programming",
        "https://en.wikibooks.org/wiki/C_Programming",
        "CC BY-SA 4.0",
    )
    val MODERN_C = SourceRef(
        "Modern C — Jens Gustedt",
        "https://gustedt.gitlabpages.inria.fr/modern-c/",
        "CC BY-NC-ND (dibaca langsung, tidak diadaptasi)",
    )
    val CPPREF_C = SourceRef(
        "cppreference.com — C reference",
        "https://en.cppreference.com/w/c",
        "CC BY-SA 3.0 / GFDL",
    )
    val RUST_BOOK = SourceRef(
        "The Rust Programming Language (\"The Book\")",
        "https://doc.rust-lang.org/book/",
        "MIT / Apache-2.0",
    )
    val RUST_BY_EXAMPLE = SourceRef(
        "Rust by Example",
        "https://doc.rust-lang.org/rust-by-example/",
        "MIT / Apache-2.0",
    )
    val RUSTLINGS = SourceRef(
        "Rustlings (latihan interaktif)",
        "https://github.com/rust-lang/rustlings",
        "MIT",
    )
    val WIKIBOOKS_X86 = SourceRef(
        "Wikibooks: x86 Assembly",
        "https://en.wikibooks.org/wiki/X86_Assembly",
        "CC BY-SA 4.0",
    )
    val RE4B = SourceRef(
        "Reverse Engineering for Beginners — Dennis Yurichev",
        "https://beginners.re/",
        "CC BY-SA 4.0",
    )
    val PC_ASM = SourceRef(
        "PC Assembly Language — Paul A. Carter",
        "https://pacman128.github.io/pcasm/",
        "Bebas didistribusikan untuk pendidikan (lihat situs)",
    )
    val OWASP = SourceRef(
        "OWASP Foundation (Top 10, Cheat Sheet Series)",
        "https://cheatsheetseries.owasp.org/",
        "CC BY-SA 4.0",
    )
    val MITRE_ATTACK = SourceRef(
        "MITRE ATT&CK®",
        "https://attack.mitre.org/",
        "Lisensi ATT&CK (bebas dipakai dengan atribusi)",
    )
    val CWE = SourceRef(
        "MITRE CWE — Common Weakness Enumeration",
        "https://cwe.mitre.org/",
        "Terms of Use CWE (bebas dipakai dengan atribusi)",
    )
    val GHIDRA = SourceRef(
        "Ghidra (NSA, open source)",
        "https://github.com/NationalSecurityAgency/ghidra",
        "Apache-2.0",
    )
    val YARA = SourceRef(
        "YARA documentation",
        "https://yara.readthedocs.io/",
        "BSD-3-Clause",
    )

    val all = listOf(
        PY_TUTORIAL, THINK_PYTHON, WIKIBOOKS_C, MODERN_C, CPPREF_C, RUST_BOOK, RUST_BY_EXAMPLE,
        RUSTLINGS, WIKIBOOKS_X86, RE4B, PC_ASM, OWASP, MITRE_ATTACK, CWE, GHIDRA, YARA,
    )
}
