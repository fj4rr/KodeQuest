package com.kodequest.app.data.content

import com.kodequest.app.data.Challenge

/**
 * Extra questions for every lesson, written once in both languages. They are appended to each lesson's
 * own challenges, so the lesson has a bigger bank and [com.kodequest.app.game.QuizDeck] can draw a
 * different set on every attempt.
 */
class BankBuilder(val en: Boolean) {
    val out = mutableListOf<Challenge>()
    fun t(id: String, en: String) = if (this.en) en else id

    fun mcq(prompt: String, options: List<String>, correct: Int, why: String, code: String? = null) {
        require(correct in options.indices) { "bank: bad answer index for '$prompt'" }
        out += Challenge.MultipleChoice(prompt, options, correct, why, code?.trimIndent(), isPractice = code != null)
    }
    fun tf(prompt: String, answer: Boolean, why: String) { out += Challenge.TrueFalse(prompt, answer, why) }
    fun output(prompt: String, code: String, vararg accepted: String, why: String) {
        out += Challenge.TypeAnswer(prompt, code.trimIndent(), accepted.toList(), why)
    }
    fun fill(prompt: String, code: String, options: List<String>, correct: Int, why: String) {
        require(correct in options.indices && "___" in code) { "bank: bad fill '$prompt'" }
        out += Challenge.FillBlank(prompt, code.trimIndent(), options, correct, why)
    }
    fun arrange(prompt: String, vararg lines: String, why: String) {
        require(lines.toSet().size == lines.size) { "bank: arrange lines must be unique" }
        out += Challenge.Arrange(prompt, lines.toList(), why)
    }
}

object Bank {
    private val cacheId by lazy { build(false) }
    private val cacheEn by lazy { build(true) }

    fun extras(lessonId: String, en: Boolean): List<Challenge> = (if (en) cacheEn else cacheId)[lessonId].orEmpty()

    /** Lesson IDs that have extra questions (for tests). */
    fun lessonIds(): Set<String> = cacheEn.keys

    private fun build(en: Boolean): Map<String, List<Challenge>> {
        val m = linkedMapOf<String, List<Challenge>>()
        fun q(id: String, block: BankBuilder.() -> Unit) { m[id] = BankBuilder(en).apply(block).out.toList() }
        val wrongOut = if (en) "What does it print?" else "Apa outputnya?"

        // ---------------- C ----------------
        q("c-hello") {
            mcq(t("Flag gcc yang menyalakan sebagian besar peringatan?", "Which gcc flag turns on most warnings?"), listOf("-O2", "-Wall", "-g", "-c"), 1, t("`-Wall` = warnings all (hampir semua).", "`-Wall` = (almost) all warnings."))
            tf(t("Setiap statement di C diakhiri titik koma.", "Every C statement ends with a semicolon."), true, t("Lupa `;` adalah error kompilasi paling umum.", "A missing `;` is the most common compile error."))
            output(wrongOut, """
                #include <stdio.h>
                int main(void) {
                    printf("%d", 10 / 3);
                    return 0;
                }
            """, "3", why = t("Pembagian dua int membuang sisa: 10 / 3 = 3.", "Dividing two ints drops the remainder: 10 / 3 = 3."))
            mcq(t("Tahap build mana yang memproses `#include`?", "Which build stage handles `#include`?"), listOf(t("Linker", "Linker"), t("Preprocessor", "Preprocessor"), t("Assembler", "Assembler"), t("Loader", "Loader")), 1, t("Preprocessor menempelkan isi header sebelum kompilasi.", "The preprocessor pastes the header in before compiling."))
            fill(t("Kompilasi hello.c jadi program bernama hello:", "Compile hello.c into a program named hello:"), "gcc ___ hello hello.c", listOf("-c", "-o", "-S", "-E"), 1, t("`-o` menentukan nama file output.", "`-o` sets the output file name."))
        }
        q("c-types") {
            output(wrongOut, """
                char c = 'A' + 2;
                printf("%c", c);
            """, "C", why = t("'A' adalah 65; 65 + 2 = 67 = 'C'.", "'A' is 65; 65 + 2 = 67 = 'C'."))
            mcq(t("Ukuran `int` yang umum di Linux x86-64?", "Typical size of `int` on x86-64 Linux?"), listOf("2 bytes", "4 bytes", "8 bytes", "1 byte"), 1, t("int biasanya 4 byte; long 8 byte.", "int is usually 4 bytes; long is 8."))
            output(wrongOut, """
                unsigned char u = 255;
                u = u + 1;
                printf("%d", u);
            """, "0", why = t("unsigned 8-bit membungkus: 255 + 1 → 0.", "Unsigned 8-bit wraps around: 255 + 1 → 0."))
            tf(t("Di C, `'A'` dan `65` bernilai sama.", "In C, `'A'` and `65` are the same value."), true, t("Karakter hanyalah angka ASCII.", "Characters are just ASCII numbers."))
            fill(t("Cetak double dengan 2 angka di belakang koma:", "Print a double with 2 decimals:"), "printf(\"___\", 3.14159);", listOf("%d", "%.2f", "%2d", "%s"), 1, t("`%.2f` → 3.14.", "`%.2f` → 3.14."))
        }
        q("c-control") {
            output(wrongOut, """
                int x = 5;
                if (x > 3) printf("big");
                else printf("small");
            """, "big", why = t("5 > 3 benar, jadi cabang if yang jalan.", "5 > 3 is true, so the if branch runs."))
            mcq(t("Loop mana yang selalu menjalankan isinya minimal sekali?", "Which loop always runs its body at least once?"), listOf("for", "while", "do-while", "switch"), 2, t("do-while mengecek kondisi di akhir.", "do-while checks the condition at the end."))
            output(wrongOut, """
                for (int i = 0; i < 3; i++)
                    printf("%d", i * i);
            """, "014", why = t("0, 1, 4 dicetak tanpa spasi.", "0, 1, 4 printed with no spaces."))
            tf(t("`continue` melewati sisa iterasi loop saat ini.", "`continue` skips the rest of the current loop iteration."), true, t("Loop lanjut ke iterasi berikutnya.", "The loop moves on to the next iteration."))
            fill(t("Lewati angka ganjil:", "Skip odd numbers:"), "for (int i = 0; i < 10; i++) {\n    if (i % 2) ___;\n    printf(\"%d \", i);\n}", listOf("break", "continue", "return", "exit"), 1, t("`continue` melompati printf untuk angka ganjil.", "`continue` skips the printf for odd numbers."))
        }
        q("c-functions") {
            output(wrongOut, """
                int sq(int n) { return n * n; }
                int main(void) { printf("%d", sq(sq(2))); }
            """, "16", why = t("sq(2) = 4, lalu sq(4) = 16.", "sq(2) = 4, then sq(4) = 16."))
            output(wrongOut, """
                void inc(int x) { x++; }
                int main(void) {
                    int a = 1;
                    inc(a);
                    printf("%d", a);
                }
            """, "1", why = t("inc menerima salinan; a tidak berubah.", "inc gets a copy; a doesn't change."))
            tf(t("Fungsi harus dideklarasikan (atau didefinisikan) sebelum dipanggil.", "A function must be declared (or defined) before it's called."), true, t("Makanya ada prototipe fungsi di header.", "That's why headers have function prototypes."))
            mcq(t("Variabel lokal `static`...", "A `static` local variable..."), listOf(t("Di-reset setiap panggilan", "Is reset every call"), t("Menyimpan nilainya antar panggilan", "Keeps its value between calls"), t("Tinggal di stack", "Lives on the stack"), t("Tidak bisa diubah", "Can't be changed")), 1, t("Ia tinggal di segmen data, bukan stack.", "It lives in the data segment, not the stack."))
            arrange(t("Susun fungsi yang menjumlahkan dua int:", "Build a function that adds two ints:"), "int add(int a, int b) {", "    int s = a + b;", "    return s;", "}", why = t("Header fungsi, hitung, return, tutup kurung.", "Signature, compute, return, closing brace."))
        }
        q("c-arrays") {
            output(wrongOut, """
                int a[] = {4, 8, 15, 16};
                printf("%d", a[2]);
            """, "15", why = t("Indeks mulai dari 0: a[2] = 15.", "Indexes start at 0: a[2] = 15."))
            output(wrongOut, """
                char s[] = "hack";
                printf("%zu", strlen(s));
            """, "4", why = t("strlen tidak menghitung null terminator.", "strlen doesn't count the null terminator."))
            mcq(t("`sizeof(s)` untuk `char s[] = \"hack\";`?", "`sizeof(s)` for `char s[] = \"hack\";`?"), listOf("4", "5", "8", "1"), 1, t("4 huruf + '\\0' = 5 byte.", "4 letters + '\\0' = 5 bytes."))
            tf(t("`strcpy` memastikan buffer tujuan cukup besar.", "`strcpy` checks that the destination buffer is big enough."), false, t("Tidak! Itulah kenapa strcpy sering jadi sumber overflow.", "Nope! That's why strcpy is a classic overflow source."))
            fill(t("Bandingkan dua string:", "Compare two strings:"), "if (___(a, b) == 0) puts(\"same\");", listOf("strcmp", "strcpy", "strlen", "strcat"), 0, t("`strcmp` mengembalikan 0 kalau sama.", "`strcmp` returns 0 when they match."))
        }
        q("c-pointers") {
            output(wrongOut, """
                int x = 5;
                int *p = &x;
                *p = 9;
                printf("%d", x);
            """, "9", why = t("p menunjuk ke x, jadi *p = 9 mengubah x.", "p points at x, so *p = 9 changes x."))
            mcq(t("`int **pp` adalah...", "`int **pp` is..."), listOf(t("Sebuah int", "An int"), t("Pointer ke pointer ke int", "A pointer to a pointer to int"), t("Array int", "An array of ints"), t("Tidak valid", "Invalid")), 1, t("Dua bintang = dua tingkat indireksi.", "Two stars = two levels of indirection."))
            tf(t("Dereference pointer NULL aman dan menghasilkan 0.", "Dereferencing a NULL pointer is safe and returns 0."), false, t("Itu undefined behavior; biasanya segfault.", "It's undefined behavior; usually a segfault."))
            output(wrongOut, """
                int a[] = {1, 2, 3};
                int *p = a;
                printf("%d", *(p + 2));
            """, "3", why = t("p + 2 menunjuk ke a[2].", "p + 2 points at a[2]."))
            fill(t("Buat p menunjuk ke x:", "Make p point to x:"), "int x = 1;\nint *p = ___x;", listOf("*", "&", "->", "#"), 1, t("`&x` = alamat x.", "`&x` = the address of x."))
        }
        q("c-memory") {
            mcq(t("Mem-free pointer yang sama dua kali disebut...", "Freeing the same pointer twice is called..."), listOf("Memory leak", "Double free", "Null deref", "Stack overflow"), 1, t("Double free bisa merusak metadata heap dan dieksploitasi.", "A double free can corrupt heap metadata and get exploited."))
            tf(t("Memori dari malloc otomatis dibebaskan saat fungsi selesai.", "Memory from malloc is freed automatically when the function returns."), false, t("Heap bertahan sampai kamu panggil free.", "Heap memory stays until you call free."))
            mcq(t("Fungsi yang mengalokasikan memori dan mengisinya nol?", "Which function allocates memory and zeroes it?"), listOf("malloc", "calloc", "realloc", "alloca"), 1, t("`calloc(n, size)` = alokasi + nol.", "`calloc(n, size)` = allocate + zero."))
            mcq(t("Lupa memanggil free menyebabkan...", "Forgetting to call free causes..."), listOf(t("Memory leak", "A memory leak"), t("Error kompilasi", "A compile error"), t("Alarm stack canary", "A stack canary alert"), t("Tidak ada apa-apa", "Nothing")), 0, t("Memori terus terpakai sampai program selesai.", "The memory stays used until the program exits."))
            fill(t("Perbesar buffer jadi 64 byte:", "Grow a buffer to 64 bytes:"), "buf = ___(buf, 64);", listOf("malloc", "realloc", "free", "memset"), 1, t("`realloc` mengubah ukuran blok yang ada.", "`realloc` resizes an existing block."))
        }

        // ---------------- Python ----------------
        q("py-hello") {
            output(wrongOut, "print(\"Hi\", \"there\", sep=\"-\")", "Hi-there", why = t("`sep` mengganti spasi di antara argumen.", "`sep` replaces the space between arguments."))
            output(wrongOut, """
                x = 5
                x += 2
                print(x)
            """, "7", why = t("`x += 2` sama dengan `x = x + 2`.", "`x += 2` is the same as `x = x + 2`."))
            mcq(t("Simbol untuk memulai komentar?", "Which symbol starts a comment?"), listOf("//", "#", "--", "/*"), 1, t("Python pakai `#`.", "Python uses `#`."))
            tf(t("`print` menambahkan baris baru di akhir secara default.", "`print` adds a newline at the end by default."), true, t("Ubah dengan `end=\"\"`.", "Change it with `end=\"\"`."))
            fill(t("Baca teks dari pengguna:", "Read text from the user:"), "name = ___(\"Name? \")", listOf("read", "input", "scan", "get"), 1, t("`input()` selalu mengembalikan str.", "`input()` always returns a str."))
        }
        q("py-types") {
            output(wrongOut, "print(type(3 / 2).__name__)", "float", why = t("`/` selalu menghasilkan float.", "`/` always gives a float."))
            output(wrongOut, "print(\"ab\" * 3)", "ababab", why = t("String dikali int = diulang.", "A string times an int repeats it."))
            output(wrongOut, "print(int(\"42\") + 1)", "43", why = t("`int()` mengubah teks jadi angka.", "`int()` turns text into a number."))
            mcq(t("`bool(\"\")` bernilai...", "`bool(\"\")` is..."), listOf("True", "False", "None", "Error"), 1, t("String kosong itu falsy.", "An empty string is falsy."))
            fill(t("Ambil 3 karakter pertama:", "Get the first 3 characters:"), "s = \"python\"\nprint(s[___])", listOf(":3", "3:", "0", "-3"), 0, t("`s[:3]` = \"pyt\".", "`s[:3]` = \"pyt\"."))
        }
        q("py-control") {
            output(wrongOut, """
                for c in "abc":
                    print(c.upper(), end="")
            """, "ABC", why = t("Setiap huruf dibesarkan, tanpa newline.", "Each letter uppercased, no newline."))
            output(wrongOut, """
                n = 0
                while n < 3:
                    n += 1
                print(n)
            """, "3", why = t("Loop berhenti saat n = 3.", "The loop stops once n = 3."))
            mcq(t("`range(2, 10, 3)` menghasilkan...", "`range(2, 10, 3)` gives..."), listOf("2, 5, 8", "2, 5, 8, 11", "3, 6, 9", "2, 4, 6, 8"), 0, t("Mulai 2, langkah 3, berhenti sebelum 10.", "Start at 2, step 3, stop before 10."))
            tf(t("Python punya statement `switch` persis seperti C.", "Python has a `switch` statement exactly like C."), false, t("Ada `match` (3.10+), tapi tanpa fall-through ala C.", "There's `match` (3.10+), but no C-style fall-through."))
            arrange(t("Cetak tanda sebuah angka:", "Print a number's sign:"), "if n > 0:", "    print(\"positive\")", "elif n < 0:", "    print(\"negative\")", "else:", "    print(\"zero\")", why = t("if → elif → else, masing-masing dengan isinya.", "if → elif → else, each with its body."))
        }
        q("py-collections") {
            output(wrongOut, """
                d = {"a": 1, "b": 2}
                print(list(d.keys()))
            """, "['a', 'b']", why = t("dict menjaga urutan penyisipan.", "dicts keep insertion order."))
            output(wrongOut, """
                nums = [3, 1, 2]
                nums.sort()
                print(nums)
            """, "[1, 2, 3]", why = t("`sort()` mengurutkan list di tempat.", "`sort()` sorts the list in place."))
            output(wrongOut, """
                a = [1, 2]
                b = a
                b.append(3)
                print(len(a))
            """, "3", why = t("a dan b adalah list yang sama.", "a and b are the same list."))
            mcq(t("Mana yang boleh jadi key dict?", "Which one can be a dict key?"), listOf("[1, 2]", "{1, 2}", "(1, 2)", "{'a': 1}"), 2, t("Key harus hashable; tuple berisi nilai immutable itu hashable.", "Keys must be hashable; a tuple of immutables is."))
            fill(t("Tambahkan item ke set:", "Add an item to a set:"), "seen = set()\nseen.___(\"10.0.0.1\")", listOf("append", "add", "push", "insert"), 1, t("Set pakai `add`, list pakai `append`.", "Sets use `add`, lists use `append`."))
        }
        q("py-functions") {
            output(wrongOut, """
                def f(x, y=10):
                    return x + y
                print(f(5))
            """, "15", why = t("y memakai nilai default 10.", "y uses its default of 10."))
            output(wrongOut, """
                sq = lambda n: n * n
                print(sq(7))
            """, "49", why = t("7 × 7 = 49.", "7 × 7 = 49."))
            output(wrongOut, """
                try:
                    1 / 0
                except ZeroDivisionError:
                    print("oops")
            """, "oops", why = t("Pembagian nol ditangkap except.", "The division by zero gets caught."))
            mcq(t("Melempar error sendiri pakai kata kunci...", "To throw your own error you use..."), listOf("throw", "raise", "error", "except"), 1, t("`raise ValueError(\"...\")`.", "`raise ValueError(\"...\")`."))
            tf(t("`*args` mengumpulkan argumen posisi tambahan ke dalam tuple.", "`*args` collects extra positional arguments into a tuple."), true, t("Dan `**kwargs` ke dalam dict.", "And `**kwargs` into a dict."))
        }
        q("py-security") {
            mcq(t("Regex yang cocok dengan satu digit atau lebih?", "Which regex matches one or more digits?"), listOf("\\d+", "\\w?", "[a-z]*", "\\s+"), 0, t("`\\d` = digit, `+` = satu atau lebih.", "`\\d` = digit, `+` = one or more."))
            tf(t("MD5 masih pilihan bagus untuk menyimpan password.", "MD5 is still a good choice for storing passwords."), false, t("Pakai bcrypt/scrypt/argon2 yang lambat dan ber-salt.", "Use slow, salted hashes like bcrypt/scrypt/argon2."))
            output(wrongOut, """
                import base64
                print(base64.b64decode("aGk=").decode())
            """, "hi", why = t("\"aGk=\" adalah base64 dari \"hi\".", "\"aGk=\" is base64 for \"hi\"."))
            fill(t("Jalankan perintah dengan aman tanpa shell:", "Run a command safely without a shell:"), "subprocess.run(___, check=True)", listOf("\"ls -la \" + path", "[\"ls\", \"-la\", path]", "f\"ls {path}\"", "os.system(path)"), 1, t("List argumen tidak diproses shell, jadi aman dari injeksi.", "An argument list skips the shell, so no injection."))
            mcq(t("Membandingkan token rahasia tanpa bocor waktu pakai...", "To compare secret tokens without timing leaks, use..."), listOf("==", "hmac.compare_digest", "str.find", "hash()"), 1, t("compare_digest butuh waktu yang sama walau beda di awal.", "compare_digest takes the same time wherever the mismatch is."))
        }

        // ---------------- Rust ----------------
        q("rs-hello") {
            output(wrongOut, """
                fn main() {
                    let x = 5;
                    let x = x * 2;
                    println!("{x}");
                }
            """, "10", why = t("Shadowing: x baru = 5 × 2.", "Shadowing: the new x = 5 × 2."))
            mcq(t("Perintah untuk build sekaligus menjalankan proyek Cargo?", "Which command builds and runs a Cargo project?"), listOf("cargo build", "cargo run", "cargo start", "rustc run"), 1, t("`cargo run`.", "`cargo run`."))
            tf(t("Mendeklarasikan ulang variabel dengan `let` (shadowing) itu boleh.", "Re-declaring a variable with `let` (shadowing) is allowed."), true, t("Bahkan tipenya boleh berubah.", "Its type can even change."))
            fill(t("Cetak sebuah nilai:", "Print a value:"), "let name = \"Ana\";\nprintln!(\"Hi {}\", ___);", listOf("name", "*name", "%name", "&&name!"), 0, t("Argumen mengisi `{}` sesuai urutan.", "Arguments fill the `{}` in order."))
            mcq(t("File sumber Rust berakhiran...", "Rust source files end with..."), listOf(".rs", ".rust", ".rt", ".r"), 0, t("Contoh: `main.rs`.", "For example `main.rs`."))
        }
        q("rs-basics") {
            output(wrongOut, """
                let n = 7;
                let kind = if n % 2 == 0 { "even" } else { "odd" };
                println!("{kind}");
            """, "odd", why = t("if adalah ekspresi; 7 ganjil.", "if is an expression; 7 is odd."))
            output(wrongOut, """
                let mut sum = 0;
                for i in 1..4 { sum += i; }
                println!("{sum}");
            """, "6", why = t("1..4 = 1, 2, 3 → 6.", "1..4 = 1, 2, 3 → 6."))
            mcq(t("Tipe integer default untuk `let x = 5;`?", "Default integer type for `let x = 5;`?"), listOf("i64", "i32", "u32", "usize"), 1, t("Rust memilih i32 kalau tidak ada petunjuk lain.", "Rust picks i32 when nothing else says otherwise."))
            tf(t("`loop` bisa mengembalikan nilai lewat `break nilai`.", "`loop` can return a value with `break value`."), true, t("`let x = loop { break 5; };`", "`let x = loop { break 5; };`"))
            fill(t("Sengaja membungkus saat overflow:", "Wrap around on overflow on purpose:"), "let y = 255u8.___(1); // 0", listOf("checked_add", "wrapping_add", "saturating_add", "add"), 1, t("wrapping_add: 255 + 1 → 0.", "wrapping_add: 255 + 1 → 0."))
        }
        q("rs-ownership") {
            tf(t("Saat owner keluar scope, nilainya di-drop.", "When the owner goes out of scope, the value is dropped."), true, t("Memori dibebaskan otomatis, tanpa GC.", "Memory is freed automatically, no GC."))
            mcq(t("Setelah `let b = a;` dengan `a: i32`, apakah a masih bisa dipakai?", "After `let b = a;` with `a: i32`, can you still use a?"), listOf(t("Tidak, sudah di-move", "No, it moved"), t("Ya, i32 itu Copy", "Yes, i32 is Copy"), t("Hanya dengan unsafe", "Only with unsafe"), t("Hanya sekali", "Only once")), 1, t("Tipe Copy disalin, bukan dipindah.", "Copy types are copied, not moved."))
            output(wrongOut, """
                fn take(s: String) -> usize { s.len() }
                fn main() {
                    let s = String::from("rust");
                    println!("{}", take(s));
                }
            """, "4", why = t("\"rust\" panjangnya 4.", "\"rust\" has length 4."))
            mcq(t("Satu nilai bisa punya berapa owner sekaligus?", "How many owners can a value have at once?"), listOf("0", "1", "2", t("Tak terbatas", "Unlimited")), 1, t("Selalu tepat satu owner.", "Always exactly one owner."))
            fill(t("Kembalikan kepemilikan dari fungsi:", "Hand ownership back from a function:"), "fn shout(s: String) -> ___ {\n    s.to_uppercase()\n}", listOf("()", "String", "&str", "&String"), 1, t("to_uppercase menghasilkan String baru milik pemanggil.", "to_uppercase makes a new String the caller owns."))
        }
        q("rs-borrowing") {
            output(wrongOut, """
                fn len(s: &String) -> usize { s.len() }
                fn main() {
                    let s = String::from("hello");
                    let n = len(&s);
                    println!("{s} {n}");
                }
            """, "hello 5", why = t("s hanya dipinjam, jadi masih bisa dipakai.", "s was only borrowed, so it's still usable."))
            output(wrongOut, """
                let s = String::from("kodequest");
                println!("{}", &s[0..4]);
            """, "kode", why = t("Slice byte 0 sampai 3.", "A slice of bytes 0 to 3."))
            mcq(t("`&str` adalah...", "`&str` is..."), listOf(t("String yang dimiliki", "An owned string"), t("Slice string pinjaman", "A borrowed string slice"), t("Satu char", "A char"), t("Satu byte", "A byte")), 1, t("Pinjaman ke data UTF-8 di tempat lain.", "A borrow of UTF-8 data stored elsewhere."))
            tf(t("Banyak `&T` (pinjaman bersama) boleh ada sekaligus.", "Many `&T` (shared borrows) can exist at the same time."), true, t("Asal tidak ada `&mut` bersamaan.", "As long as there's no `&mut` alongside."))
            fill(t("Pinjam tanpa mengambil kepemilikan:", "Borrow without taking ownership:"), "let n = count(___text);", listOf("*", "&", "mut ", "move "), 1, t("`&text` membuat referensi.", "`&text` makes a reference."))
        }
        q("rs-enums") {
            output(wrongOut, """
                let v: Option<i32> = Some(3);
                println!("{}", v.unwrap_or(0) + 1);
            """, "4", why = t("Some(3) → 3, lalu + 1.", "Some(3) → 3, then + 1."))
            output(wrongOut, """
                let r: Result<i32, String> = Err("bad".into());
                match r {
                    Ok(n) => println!("{n}"),
                    Err(e) => println!("error: {e}"),
                }
            """, "error: bad", why = t("r adalah Err, jadi cabang Err yang jalan.", "r is Err, so the Err arm runs."))
            mcq(t("`Result<T, E>` punya dua varian apa?", "Which two variants does `Result<T, E>` have?"), listOf("Some / None", "Ok / Err", "Pass / Fail", "True / False"), 1, t("Ok(T) untuk sukses, Err(E) untuk gagal.", "Ok(T) for success, Err(E) for failure."))
            tf(t("`?` hanya bisa dipakai di fungsi yang mengembalikan Result atau Option.", "`?` only works in a function that returns Result or Option."), true, t("Karena ia mengembalikan error lebih awal.", "Because it returns the error early."))
            mcq(t("Lengan `_` dalam match artinya...", "The `_` arm in a match means..."), listOf("Error", t("Cocok dengan apa pun selainnya", "Match anything else"), t("Lewati kompilasi", "Skip compiling"), "Null"), 1, t("Wildcard penangkap semua.", "A catch-all wildcard."))
        }

        // ---------------- Assembly & RE ----------------
        q("asm-binary") {
            mcq(t("0b1010 dalam desimal?", "0b1010 in decimal?"), listOf("8", "10", "12", "5"), 1, "8 + 2 = 10.")
            output(t("0x10 + 0x10 dalam hex (format 0x..):", "0x10 + 0x10 in hex (format 0x..):"), "0x10 + 0x10", "0x20", "0X20", "20", why = "16 + 16 = 32 = 0x20.")
            mcq(t("Berapa bit dalam satu byte?", "How many bits in a byte?"), listOf("4", "8", "16", "32"), 1, t("1 byte = 8 bit = 2 digit hex.", "1 byte = 8 bits = 2 hex digits."))
            tf(t("Di little-endian, byte paling signifikan disimpan duluan.", "In little-endian, the most significant byte is stored first."), false, t("Yang duluan justru byte paling kecil (least significant).", "The least significant byte comes first."))
            mcq(t("Nilai unsigned terbesar dalam 16 bit?", "Largest unsigned value in 16 bits?"), listOf("255", "32767", "65535", "65536"), 2, "2¹⁶ − 1 = 65535.")
        }
        q("asm-registers") {
            output(t("Berapa rax di akhir?", "What is rax at the end?"), """
                mov rax, 10
                sub rax, 3
                add rax, rax
            """, "14", "0xe", "0xE", why = t("10 − 3 = 7, lalu 7 + 7 = 14.", "10 − 3 = 7, then 7 + 7 = 14."))
            mcq(t("`eax` adalah ___ bit bawah dari rax", "`eax` is the lower ___ bits of rax"), listOf("8", "16", "32", "64"), 2, t("rax 64-bit, eax 32-bit, ax 16-bit, al 8-bit.", "rax 64-bit, eax 32, ax 16, al 8."))
            mcq(t("Register mana yang menunjuk instruksi berikutnya?", "Which register points to the next instruction?"), listOf("rsp", "rbp", "rip", "rax"), 2, t("rip = instruction pointer.", "rip = instruction pointer."))
            tf(t("`mov rax, rbx` mengubah rbx.", "`mov rax, rbx` changes rbx."), false, t("Hanya tujuan (rax) yang berubah.", "Only the destination (rax) changes."))
            fill(t("Nolkan rcx dengan cara klasik:", "Zero rcx the classic way:"), "___ rcx, rcx", listOf("mov", "xor", "add", "cmp"), 1, t("x XOR x = 0.", "x XOR x = 0."))
        }
        q("asm-flow") {
            mcq(t("`test eax, eax` lalu `jz` akan lompat jika...", "`test eax, eax` then `jz` jumps when..."), listOf(t("eax bernilai 0", "eax is 0"), t("eax negatif", "eax is negative"), t("eax bernilai 1", "eax is 1"), t("selalu", "always")), 0, t("test = AND tanpa simpan; ZF=1 kalau hasilnya 0.", "test = AND without storing; ZF=1 if the result is 0."))
            tf(t("`jmp` selalu lompat, apa pun flag-nya.", "`jmp` always jumps, whatever the flags are."), true, t("Lompatan tanpa syarat.", "An unconditional jump."))
            mcq(t("Lompatan untuk 'lebih besar' unsigned?", "Which jump is for unsigned 'above'?"), listOf("jg", "ja", "jl", "jb"), 1, t("ja/jb unsigned, jg/jl signed.", "ja/jb are unsigned, jg/jl are signed."))
            output(t("Berapa kali isi loop berjalan?", "How many times does the loop body run?"), """
                mov ecx, 4
                .top:
                  ; body
                  dec ecx
                  jnz .top
            """, "4", why = t("ecx 4 → 3 → 2 → 1 → 0, berhenti saat 0.", "ecx 4 → 3 → 2 → 1 → 0, stops at 0."))
            fill(t("Lompat jika sama:", "Jump if equal:"), "cmp rdi, 5\n___ .five", listOf("jne", "je", "jg", "jb"), 1, t("je = jump if equal (ZF=1).", "je = jump if equal (ZF=1)."))
        }
        q("asm-stack") {
            mcq(t("Instruksi untuk kembali dari fungsi?", "Which instruction returns from a function?"), listOf("jmp", "ret", "leave", "iret"), 1, t("`ret` mem-pop alamat kembali ke rip.", "`ret` pops the return address into rip."))
            tf(t("Di x86-64, stack tumbuh ke alamat yang lebih rendah.", "On x86-64, the stack grows toward lower addresses."), true, t("push mengurangi rsp.", "push decreases rsp."))
            mcq(t("Argumen kedua di Linux x86-64?", "Second argument on Linux x86-64?"), listOf("rdi", "rsi", "rdx", "rcx"), 1, "rdi, rsi, rdx, rcx, r8, r9.")
            output(t("rsp = 0x2000. Setelah `push rax` lalu `push rbx`, rsp = ? (format 0x...)", "rsp = 0x2000. After `push rax` then `push rbx`, rsp = ? (format 0x...)"), "push rax\npush rbx", "0x1FF0", "0x1ff0", why = t("Dua push × 8 byte = 16 = 0x10.", "Two pushes × 8 bytes = 16 = 0x10."))
            arrange(t("Susun prolog fungsi klasik:", "Build a classic function prologue:"), "push rbp", "mov rbp, rsp", "sub rsp, 16", why = t("Simpan rbp lama, set frame baru, sisihkan ruang lokal.", "Save the old rbp, set the new frame, reserve local space."))
        }
        q("asm-tools") {
            mcq(t("Perintah untuk tahu jenis file (ELF, PE, skrip)?", "Which command tells you a file's type (ELF, PE, script)?"), listOf("strings", "file", "gdb", "nm"), 1, t("`file` membaca magic bytes.", "`file` reads the magic bytes."))
            mcq(t("Di gdb, pasang breakpoint di main dengan...", "In gdb, set a breakpoint at main with..."), listOf("b main", "run main", "stop main", "bp main"), 0, t("`b` = `break`.", "`b` is short for `break`."))
            tf(t("Analisis statis = mempelajari biner tanpa menjalankannya.", "Static analysis means studying a binary without running it."), true, t("Contoh: strings, objdump, Ghidra.", "e.g. strings, objdump, Ghidra."))
            mcq(t("Tool untuk melacak system call program Linux?", "Which tool traces a Linux program's system calls?"), listOf("strace", "grep", "objdump", "hexdump"), 0, t("`strace ./a.out`.", "`strace ./a.out`."))
            fill(t("Tampilkan string minimal 8 karakter:", "Show printable strings at least 8 characters long:"), "strings ___ 8 ./sample", listOf("-n", "-x", "-a", "-s"), 0, t("`-n` = panjang minimum.", "`-n` = minimum length."))
        }
        q("asm-malware") {
            output(t("Kunci 0x42, ciphertext 0x2A. Byte plaintext-nya (0x..)?", "Key 0x42, ciphertext 0x2A. What's the plaintext byte (0x..)?"), "plain = 0x2A ^ 0x42", "0x68", "0X68", "68", why = t("0x2A XOR 0x42 = 0x68 ('h').", "0x2A XOR 0x42 = 0x68 ('h')."))
            mcq(t("Opcode 0x90 adalah...", "Opcode 0x90 is..."), listOf("ret", "nop", "int3", "jmp"), 1, t("NOP = tidak melakukan apa-apa.", "NOP = do nothing."))
            tf(t("Analisis malware tak dikenal di laptop harian biar cepat.", "Analyze unknown malware on your everyday laptop to save time."), false, t("Selalu pakai VM terisolasi tanpa jaringan.", "Always use an isolated VM with no network."))
            mcq(t("Bagian `strings:` di aturan YARA berisi...", "A YARA rule's `strings:` section holds..."), listOf(t("Pola yang dicari", "Patterns to look for"), t("File yang dipindai", "The file to scan"), t("Format output", "The output format"), t("Register CPU", "CPU registers")), 0, t("Lalu `condition:` memutuskan kapan cocok.", "Then `condition:` decides when it matches."))
            mcq(t("Apa yang biasanya dilakukan 'packing' pada biner?", "What does 'packing' a binary usually do?"), listOf(t("Mengompres/enkripsi kode yang dibuka saat runtime", "Compresses/encrypts code that unpacks at runtime"), t("Menambah simbol debug", "Adds debug symbols"), t("Membuatnya open-source", "Makes it open source"), t("Menghapusnya", "Deletes it")), 0, t("Packer menyembunyikan kode asli dari analisis statis.", "Packers hide the real code from static analysis."))
        }
        // ---------------- Advanced lessons ----------------
        q("c-structs") {
            fill(t("Deklarasikan tipe struct dengan nama pendek:", "Declare a struct type with a short name:"), "___ struct { int x, y; } Point;", listOf("define", "typedef", "using", "type"), 1, t("`typedef` memberi alias untuk tipe.", "`typedef` creates an alias for a type."))
            tf(t("Membuka file dengan mode \"w\" menghapus isi lamanya.", "Opening a file in \"w\" mode erases its old contents."), true, t("Pakai \"a\" untuk menambah di akhir.", "Use \"a\" to append instead."))
        }
        q("c-format") {
            tf(t("`printf(\"%s\", name)` aman walaupun name berisi `%n`.", "`printf(\"%s\", name)` is safe even if name contains `%n`."), true, t("Isi name hanya dicetak sebagai data.", "name is only printed as data."))
            mcq(t("Specifier yang biasa dipakai untuk membocorkan alamat dari stack?", "Which specifier is typically used to leak addresses off the stack?"), listOf("%d", "%p", "%c", "%%"), 1, t("`%p` mencetak nilai seukuran pointer dalam hex.", "`%p` prints pointer-sized values in hex."))
        }
        q("py-oop") {
            output(wrongOut, """
                class P:
                    def __init__(self, n): self.n = n
                    def __str__(self): return "P" + str(self.n)
                print(P(7))
            """, "P7", why = t("print memakai `__str__`.", "print uses `__str__`."))
            tf(t("Atribut yang diset lewat `self.x` di __init__ dimiliki tiap objek sendiri-sendiri.", "Attributes set via `self.x` in __init__ belong to each object separately."), true, t("Itu atribut instance, bukan atribut class.", "Those are instance attributes, not class attributes."))
        }
        q("py-async") {
            mcq(t("Fungsi yang dideklarasikan dengan `async def` disebut...", "A function declared with `async def` is called a..."), listOf("thread", "coroutine", "lambda", "generator"), 1, t("Memanggilnya menghasilkan objek coroutine.", "Calling it gives you a coroutine object."))
            fill(t("Jalankan banyak coroutine bersamaan:", "Run many coroutines at once:"), "results = await asyncio.___(a(), b(), c())", listOf("gather", "join", "all", "spawn"), 0, t("`asyncio.gather` menunggu semuanya.", "`asyncio.gather` waits for all of them."))
        }
        q("rs-traits") {
            tf(t("Satu tipe boleh mengimplementasi banyak trait.", "One type can implement many traits."), true, t("Misalnya Debug, Clone, dan trait buatanmu sekaligus.", "e.g. Debug, Clone, and your own trait all at once."))
            fill(t("Implementasikan trait Attack untuk Goblin:", "Implement the Attack trait for Goblin:"), "impl Attack ___ Goblin {\n    fn damage(&self) -> u32 { 3 }\n}", listOf("for", "on", "in", "with"), 0, t("Sintaks: `impl Trait for Type`.", "Syntax: `impl Trait for Type`."))
        }
        q("rs-concurrency") {
            tf(t("`Rc<T>` boleh dikirim ke thread lain.", "`Rc<T>` can be sent to another thread."), false, t("Rc tidak Send; pakai Arc.", "Rc isn't Send; use Arc."))
            fill(t("Tunggu thread selesai:", "Wait for the thread to finish:"), "let h = thread::spawn(|| work());\nh.___().unwrap();", listOf("wait", "join", "end", "await"), 1, t("`join` memblokir sampai thread selesai.", "`join` blocks until the thread is done."))
        }
        q("asm-elf") {
            mcq(t("Section untuk variabel global yang bernilai nol?", "Which section holds zero-initialized globals?"), listOf(".text", ".bss", ".rodata", ".plt"), 1, t("`.bss` tidak memakan tempat di file.", "`.bss` takes no space in the file."))
            fill(t("Cek proteksi sebuah biner:", "Check a binary's protections:"), "___ --file=./app", listOf("checksec", "readelf", "strings", "file"), 0, t("checksec menampilkan NX, PIE, canary, RELRO.", "checksec shows NX, PIE, canary, RELRO."))
        }
        q("asm-antidebug") {
            mcq(t("Di Linux, field mana di /proc/self/status yang bukan 0 saat di-debug?", "On Linux, which /proc/self/status field is non-zero when debugged?"), listOf("TracerPid", "PPid", "Uid", "VmRSS"), 0, t("TracerPid = PID debugger yang menempel.", "TracerPid = the attached debugger's PID."))
            tf(t("`upx -d` bisa membongkar semua packer.", "`upx -d` can unpack every packer."), false, t("Hanya UPX standar; packer lain butuh unpacking manual.", "Only standard UPX; other packers need manual unpacking."))
        }
        return m
    }
}
