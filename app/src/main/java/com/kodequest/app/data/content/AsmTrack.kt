package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

val AsmTrack = Track(
    id = TrackId.ASM,
    title = "Assembly & Reverse Engineering",
    tagline = "Bicara langsung dengan CPU",
    description = "Belajar x86-64 untuk membaca apa yang benar-benar dijalankan CPU. Skill inti untuk analisis malware, mencari kerentanan di binary tanpa source code, dan menyelesaikan crackme/CTF.",
    icon = "ASM",
    sources = listOf(Sources.WIKIBOOKS_X86, Sources.RE4B, Sources.PC_ASM, Sources.GHIDRA, Sources.YARA, Sources.MITRE_ATTACK),
    modules = listOf(
        module("Bahasa Mesin") {
            lesson("asm-binary", "Biner, Hex & Endianness", "Cara CPU melihat data", 10) {
                h("Semua hanyalah bit")
                p("CPU hanya mengerti **bit** (0/1). 8 bit = 1 **byte**. Programmer menulis byte dalam **heksadesimal** (basis 16) karena 1 digit hex = tepat 4 bit.")
                visual(VisualKind.BINARY)
                code("text", """
                    Desimal   Biner        Hex
                    10        0000 1010    0x0A
                    65        0100 0001    0x41  ('A')
                    255       1111 1111    0xFF
                """)
                h("Bilangan negatif: two's complement")
                p("Untuk membuat -x: balik semua bit lalu tambah 1. Jadi pada 8 bit, `0xFF` bisa berarti **255** (unsigned) atau **-1** (signed). Instruksinya yang menentukan tafsirannya.")
                h("Little-endian")
                p("x86 menyimpan byte paling **kecil** lebih dulu. Nilai 32-bit `0x12345678` tersimpan di memori sebagai `78 56 34 12`.")
                tip("Saat melihat hex dump dan alamat tampak \"terbalik\", ingat little-endian!")
                video("4gwYkEK0gOk", "Assembly Language in 100 Seconds", "Fireship")

                mcq("0x1F dalam desimal?", listOf("15", "31", "32", "16"), 1, "1×16 + 15 = 31.")
                output("Tulis 200 dalam hex (format 0x..):", "desimal: 200", "0xC8", "0xc8", "C8", "c8", why = "200 = 12×16 + 8 → C8.")
                mcq("Byte `0xFF` sebagai signed 8-bit bernilai...", listOf("255", "-1", "-127", "0"), 1, "Two's complement: 0xFF = -1.")
                mcq("Bagaimana 0xDEADBEEF disimpan di memori little-endian?", listOf("DE AD BE EF", "EF BE AD DE", "BE EF DE AD", "FE EB DA ED"), 1, "Byte terendah (EF) disimpan pertama.")
                tf("1 digit hex mewakili 4 bit.", true, "16 = 2⁴.")

                cyber {
                    blue("Analis forensik membaca hex dump untuk mengenali *magic bytes*: `4D 5A` (\"MZ\") = executable Windows, `7F 45 4C 46` = ELF, `50 4B` = ZIP/APK/DOCX.")
                    red("Saat menulis payload, alamat harus ditulis little-endian. Byte nol (`0x00`) sering memutus string di fungsi seperti strcpy, jadi payload harus menghindarinya (bad characters).")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.PC_ASM)
            }

            lesson("asm-registers", "Register & Instruksi Dasar", "mov, add, sub, xor di x86-64", 14) {
                h("Register: variabel super cepat di CPU")
                bullets(
                    "`rax` akumulator, juga tempat **nilai kembali** fungsi",
                    "`rbx`, `rcx`, `rdx`, `rsi`, `rdi`, `r8`–`r15` serbaguna",
                    "`rsp` stack pointer (puncak stack)",
                    "`rbp` base pointer (dasar frame fungsi)",
                    "`rip` instruction pointer (instruksi berikutnya)",
                )
                p("`eax` adalah 32 bit bawah dari `rax`, `ax` 16 bit bawah, `al` 8 bit bawah. Menulis ke `eax` otomatis mengosongkan 32 bit atas `rax`.")
                h("Sintaks Intel")
                code("asm", """
                    mov rax, 5        ; rax = 5   (tujuan, sumber)
                    mov rbx, rax      ; rbx = rax
                    add rax, 10       ; rax = rax + 10
                    sub rbx, 2        ; rbx = rbx - 2
                    imul rax, rbx     ; rax = rax * rbx
                    xor rcx, rcx      ; rcx = 0 (trik cepat)
                    mov [rbp-8], rax  ; simpan ke memori (variabel lokal)
                """)
                info("Ada dua sintaks: **Intel** (`mov rax, 5`, dipakai Ghidra/IDA/Windows) dan **AT&T** (`movq ${'$'}5, %rax`, default GNU objdump/gdb). Pakai `objdump -M intel` untuk Intel.")
                visual(VisualKind.X86_CPU)
                video("pVQNkCVs_Uk", "x86-64 Assembly Crash Course", "YouTube")

                mcq("Register yang menyimpan nilai kembali fungsi (System V/Windows x64)?", listOf("rbx", "rax", "rsp", "rip"), 1, "Konvensi: hasil di rax.")
                output("Berapa nilai rax di akhir?", """
                    mov rax, 6
                    mov rbx, 4
                    add rax, rbx
                    sub rax, 3
                """, "7", why = "6 + 4 - 3 = 7.")
                mcq("Apa efek `xor eax, eax`?", listOf("eax = 1", "eax = 0", "eax tidak berubah", "Error"), 1, "x XOR x = 0; instruksi pendek favorit compiler.")
                tf("Dalam sintaks Intel, operand pertama adalah tujuan.", true, "`mov tujuan, sumber`.")
                fill("Gandakan nilai rax:", "___ rax, rax", listOf("mov", "add", "xor", "cmp"), 1, "rax + rax = 2 × rax.")
                output("Berapa rax?", """
                    mov rax, 3
                    imul rax, rax
                    add rax, 1
                """, "10", why = "3 × 3 + 1 = 10.")

                cyber {
                    blue("Analis malware mengenali pola instruksi: loop `xor byte [rsi], key` menandakan dekripsi string/payload sederhana, kandidat rule YARA.")
                    red("Shellcode dibuat dari instruksi mentah. Trik seperti `xor eax, eax` dipilih karena tidak menghasilkan byte nol.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B)
            }

            lesson("asm-flow", "Flag, cmp & Lompatan", "Bagaimana if dan loop terlihat di assembly", 14) {
                h("RFLAGS")
                bullets(
                    "**ZF** (zero): hasil operasi = 0",
                    "**SF** (sign): hasil negatif",
                    "**CF** (carry): unsigned overflow/borrow",
                    "**OF** (overflow): signed overflow",
                )
                p("`cmp a, b` menghitung `a - b` **hanya untuk mengubah flag**, hasilnya dibuang. `test a, b` melakukan AND untuk flag. Lalu lompatan bersyarat membaca flag.")
                code("text", """
                    je / jz    lompat jika sama (ZF=1)
                    jne / jnz  lompat jika beda (ZF=0)
                    jl / jg    lebih kecil / besar (signed)
                    jb / ja    lebih kecil / besar (unsigned)
                """)
                h("if di C → assembly")
                code("c", """
                    if (x == 1337) menang(); else kalah();
                """)
                code("asm", """
                    cmp edi, 1337
                    jne .kalah
                    call menang
                    jmp .selesai
                .kalah:
                    call kalah
                .selesai:
                """)
                h("Loop")
                code("asm", """
                    xor eax, eax        ; sum = 0
                    mov ecx, 1          ; i = 1
                .loop:
                    add eax, ecx
                    inc ecx
                    cmp ecx, 6
                    jl .loop            ; while (i < 6)
                """)
                visual(VisualKind.X86_CPU)
                tip("Di Lab CPU x86, pilih contoh \"Cek password (crackme mini)\" lalu ubah input sampai rax = 1!")

                mcq("`cmp rax, rbx` sebenarnya menghitung...", listOf("rax + rbx", "rax - rbx (hanya flag)", "rax AND rbx", "rax * rbx"), 1, "cmp = sub tanpa menyimpan hasil.")
                mcq("Lompatan untuk perbandingan **signed** 'lebih kecil'?", listOf("jb", "jl", "ja", "jz"), 1, "jl untuk signed, jb untuk unsigned.")
                tf("Setelah `cmp eax, eax`, ZF bernilai 1.", true, "eax - eax = 0, jadi ZF=1.")
                fill("Lompat ke .gagal jika password tidak sama:", "cmp eax, 0x1337\n___ .gagal", listOf("je", "jne", "jmp", "call"), 1, "jne = jump if not equal.")
                arrange("Susun loop yang menghitung mundur dari 3:", "mov ecx, 3", ".ulang:", "dec ecx", "jnz .ulang", why = "Set counter, label, kurangi, ulang selama belum nol.")

                cyber(lab = "Buka Lab CPU x86 → contoh crackme mini, dan cari input yang benar.") {
                    blue("Analisis sandbox evasion: malware sering memakai `cmp` + `jne` untuk mengecek apakah berjalan di VM (misalnya instruksi `cpuid`). Mengenali pola ini membantu analis membuat deteksi.")
                    red("Patching: mengganti `jne` (opcode 0x75) menjadi `je` (0x74) atau `nop` membalik logika cek. Teknik klasik crackme, lakukan hanya pada software milikmu atau challenge CTF.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B)
            }
        },

        module("Reverse Engineering") {
            lesson("asm-stack", "Stack, call & Calling Convention", "Prolog, epilog, dan argumen fungsi", 15) {
                h("Stack tumbuh ke bawah")
                p("`push` mengurangi `rsp` 8 byte lalu menulis nilai; `pop` membaca lalu menambah `rsp`. `call` mendorong **return address** lalu lompat; `ret` mengambilnya kembali.")
                code("asm", """
                    fungsi:
                        push rbp          ; prolog: simpan frame lama
                        mov rbp, rsp      ; frame baru
                        sub rsp, 16       ; ruang variabel lokal
                        ...
                        leave             ; = mov rsp, rbp ; pop rbp
                        ret               ; lompat ke return address
                """)
                h("Calling convention")
                bullets(
                    "**System V (Linux/macOS)**: argumen di `rdi, rsi, rdx, rcx, r8, r9`, sisanya di stack.",
                    "**Windows x64**: argumen di `rcx, rdx, r8, r9` + 32 byte *shadow space*.",
                    "Nilai kembali di `rax` pada keduanya.",
                )
                visual(VisualKind.X86_CPU)
                visual(VisualKind.STACK_OVERFLOW)
                info("Struktur frame dari alamat tinggi ke rendah: argumen ekstra → **return address** → saved rbp → variabel lokal (buffer). Inilah kenapa overflow buffer lokal bisa mencapai return address.")

                mcq("Argumen pertama fungsi di Linux x86-64 ada di register...", listOf("rax", "rdi", "rcx", "rsp"), 1, "System V: rdi, rsi, rdx, rcx, r8, r9.")
                mcq("Argumen pertama di Windows x64?", listOf("rdi", "rcx", "rdx", "rax"), 1, "Windows: rcx, rdx, r8, r9.")
                tf("`push` menambah nilai rsp.", false, "Stack tumbuh ke bawah: push mengurangi rsp.")
                mcq("Apa yang didorong `call` ke stack?", listOf("Nilai rax", "Return address", "Argumen pertama", "rbp"), 1, "Alamat instruksi setelah call.")
                output("Jika rsp = 0x1000, berapa rsp setelah `push rax`? (format 0x...)", "push rax", "0xFF8", "0xff8", "0x0FF8", "0x0ff8", why = "0x1000 - 8 = 0xFF8.")

                cyber {
                    blue("Mitigasi modern: stack canary, NX/DEP (stack tidak bisa dieksekusi), ASLR (alamat acak), dan Intel CET shadow stack yang menyimpan salinan return address di hardware.")
                    red("Return-Oriented Programming (ROP) merangkai potongan kode yang diakhiri `ret` (*gadget*) untuk mem-bypass NX. Pelajari di ROP Emporium atau pwn.college.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B); source(Sources.PC_ASM)
            }

            lesson("asm-tools", "Toolkit Reverse Engineering", "file, strings, objdump, gdb, Ghidra", 15) {
                h("Analisis statis vs dinamis")
                bullets(
                    "**Statis**: membaca binary tanpa menjalankannya (strings, disassembler, decompiler).",
                    "**Dinamis**: menjalankan di lingkungan terkontrol dan mengamati (debugger, strace, sandbox).",
                )
                h("Alur kerja dasar")
                code("bash", """
                    file ./target                  # jenis file, arsitektur, stripped?
                    strings -n 6 ./target | less   # teks menarik: URL, pesan, password
                    checksec --file=./target       # mitigasi: NX, PIE, canary, RELRO
                    objdump -d -M intel ./target | less
                    gdb ./target                   # break main, run, ni, info registers
                """)
                h("Ghidra")
                p("Ghidra adalah suite RE open source dari NSA (Apache-2.0). Fitur andalannya **decompiler** yang mengubah assembly kembali menjadi pseudo-C. Alternatif lain: Cutter/rizin, radare2, dan x64dbg (Windows).")
                tip("Langkah awal di Ghidra: cari fungsi `main` (atau entry → `__libc_start_main`), lihat *Defined Strings*, lalu ikuti cross-reference (XREF) dari string menarik.")
                h("Pola umum dari compiler")
                code("asm", """
                    ; for (int i = 0; i < n; i++) sum += arr[i];
                    mov eax, DWORD PTR [rdi+rcx*4]   ; arr[i], 4 = sizeof(int)
                    add edx, eax
                    add rcx, 1
                    cmp rcx, rsi
                    jl  .loop
                """)
                video("a9W3awW3ijE", "x86/x86-64 Assembly Introduction", "YouTube")

                mcq("Tool untuk menampilkan teks yang bisa dibaca di binary?", listOf("file", "strings", "ls", "chmod"), 1, "`strings` mencari deretan karakter printable.")
                mcq("Fitur Ghidra yang mengubah assembly menjadi pseudo-C?", listOf("Debugger", "Decompiler", "Assembler", "Linker"), 1, "Decompiler.")
                tf("Analisis dinamis berarti menjalankan sampel dan mengamati perilakunya.", true, "Lakukan di VM terisolasi!")
                fill("Disassemble dengan sintaks Intel:", "objdump -d ___ ./a.out", listOf("-intel", "-M intel", "--syntax=att", "-S"), 1, "`-M intel`.")
                mcq("`[rdi+rcx*4]` kemungkinan besar mengakses...", listOf("String", "Elemen array int ke-rcx", "Fungsi", "Register flag"), 1, "Skala 4 = ukuran int.")

                cyber {
                    blue("Triage malware: hash → cek reputasi → `strings`/FLOSS untuk IOC (domain, IP, mutex) → analisis di Ghidra → buat rule YARA dan deteksi EDR.")
                    blue("Selalu analisis sampel di VM terisolasi tanpa folder bersama, dengan snapshot, dan jaringan diarahkan ke INetSim/FakeNet.")
                    red("Red team memakai RE untuk menemukan kerentanan di software tertutup (binary diffing patch Tuesday untuk menemukan bug yang baru ditambal = *1-day*). Selalu dalam scope dan izin yang jelas.")
                }
                source(Sources.GHIDRA); source(Sources.RE4B)
            }

            lesson("asm-malware", "Crackme, Patching & Deteksi", "Studi kasus RE yang etis", 15) {
                h("Membedah crackme")
                p("Crackme adalah program kecil yang sengaja dibuat untuk dipecahkan. Alurnya: temukan fungsi pengecek, pahami algoritmanya, lalu cari input yang benar (*keygen*) atau ubah lompatan (*patch*).")
                code("asm", """
                    mov  edi, DWORD PTR [rbp-4]   ; input user
                    xor  edi, 0x55
                    cmp  edi, 0x56C               ; 1388
                    jne  .salah
                """)
                p("Dibalik: `input XOR 0x55 == 0x56C` → `input = 0x56C XOR 0x55 = 0x539 = 1337`. XOR adalah operasi yang bisa dibalik dengan dirinya sendiri.")
                visual(VisualKind.X86_CPU)
                h("Dari analisis ke deteksi (blue team)")
                code("yara", """
                    rule Contoh_XOR_Loader
                    {
                        meta:
                            description = "Contoh edukasi: loop dekripsi XOR + string mencurigakan"
                        strings:
                            ${'$'}s1 = "VirtualAlloc" ascii
                            ${'$'}x1 = { 80 34 ?? 55 }   // xor byte [reg+reg], 0x55
                        condition:
                            uint16(0) == 0x5A4D and all of them
                    }
                """, "rule YARA sederhana")
                warn("Etika: RE hanya untuk software milikmu, challenge CTF, sampel malware di lab terisolasi, atau dengan izin. Melanggar lisensi/DRM atau menyebarkan crack bisa melanggar hukum.")
                video("Z1AvA28-3AI", "x86 Assembly Crash Course", "YouTube")

                output("input XOR 0x10 == 0x31. Berapa input (hex, 0x..)?", "cmp (input ^ 0x10), 0x31", "0x21", why = "0x31 XOR 0x10 = 0x21.")
                mcq("Opcode short jump `jne` adalah 0x75. Patch apa yang membalik logikanya?", listOf("0x74 (je)", "0x90 (nop)", "0xC3 (ret)", "0xCC (int3)"), 0, "0x74 = je, kebalikan jne.")
                tf("XOR dengan kunci yang sama dua kali mengembalikan data asli.", true, "(a ^ k) ^ k = a.")
                mcq("Di YARA, `uint16(0) == 0x5A4D` memeriksa...", listOf("File ZIP", "Header 'MZ' executable Windows", "Ukuran file", "Entropy"), 1, "MZ little-endian = 0x5A4D.")
                fill("Kondisi YARA agar semua string cocok:", "condition:\n    ___ of them", listOf("any", "all", "none", "each"), 1, "`all of them`.")

                cyber(lab = "Coba Lab CPU x86 → \"Cek password\" dan buktikan jawabannya 1337.") {
                    blue("Hasil RE menjadi IOC dan rule YARA/Sigma yang dibagikan ke komunitas (misalnya lewat MISP). Petakan perilaku ke MITRE ATT&CK, contoh T1027 Obfuscated Files or Information untuk payload ter-XOR.")
                    red("Red team membuat payload custom agar tidak terdeteksi signature statis, sehingga blue team beralih ke deteksi perilaku. Memahami kedua sisi membuatmu analis yang lebih baik.")
                    red("Platform latihan legal: crackmes.one, picoCTF (kategori Reverse Engineering), Flare-On Challenge tahunan, dan pwn.college.")
                }
                source(Sources.RE4B); source(Sources.YARA); source(Sources.MITRE_ATTACK)
            }
        }
    ),
)
