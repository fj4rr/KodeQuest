package com.kodequest.app.data.content

import com.kodequest.app.data.Module
import com.kodequest.app.data.TrackId

/**
 * Advanced lessons (v0.7), written once in both languages with `t(id, en)`.
 * They're added as a final module to each track, so they unlock after the existing lessons.
 */
object NewLessons {
    fun module(track: TrackId, en: Boolean): Module {
        fun t(id: String, e: String) = if (en) e else id
        return when (track) {
            TrackId.C -> module(t("Lanjutan", "Advanced")) {
                lesson("c-structs", t("Struct & File I/O", "Structs & File I/O"), t("struct, typedef, fopen, dan fprintf", "struct, typedef, fopen, and fprintf"), 14) {
                    h(t("Struct: mengelompokkan data", "Structs: grouping data"))
                    p(t("**struct** menggabungkan beberapa variabel jadi satu tipe baru. Field disimpan berurutan di memori (kadang dengan *padding* supaya rapi).", "A **struct** bundles several variables into one new type. Fields sit next to each other in memory (sometimes with *padding* for alignment)."))
                    code("c", """
                        typedef struct {
                            char name[16];
                            int  level;
                            int  hp;
                        } Player;

                        Player p = { "Ana", 3, 100 };
                        p.hp -= 10;              // dot for a variable
                        Player *pp = &p;
                        pp->level++;             // arrow for a pointer
                    """)
                    tip(t("`typedef` memberi nama pendek, jadi kamu bisa menulis `Player` alih-alih `struct Player`.", "`typedef` gives a short name, so you can write `Player` instead of `struct Player`."))
                    h(t("Membaca & menulis file", "Reading & writing files"))
                    code("c", """
                        FILE *f = fopen("save.txt", "w");   // "r" read, "w" write, "a" append
                        if (f == NULL) { perror("fopen"); return 1; }
                        fprintf(f, "%s %d\n", p.name, p.level);
                        fclose(f);

                        f = fopen("save.txt", "r");
                        char name[16]; int lvl;
                        if (fscanf(f, "%15s %d", name, &lvl) == 2) printf("%s Lv%d\n", name, lvl);
                        fclose(f);
                    """)
                    warn(t("Selalu cek hasil `fopen` dan batasi lebar `%s` di `fscanf` (contoh `%15s`), kalau tidak isi file bisa meluapkan buffer.", "Always check `fopen`'s result and limit `%s` width in `fscanf` (like `%15s`), or file contents can overflow your buffer."))

                    mcq(t("Akses field lewat variabel struct (bukan pointer) pakai...", "To reach a field through a struct variable (not a pointer) you use..."), listOf(".", "->", "::", "#"), 0, t("`p.hp`; panah `->` untuk pointer.", "`p.hp`; the arrow `->` is for pointers."))
                    tf(t("`fopen` mengembalikan NULL kalau file gagal dibuka.", "`fopen` returns NULL when the file can't be opened."), true, t("Makanya selalu cek NULL.", "That's why you always check for NULL."))
                    mcq(t("Mode fopen untuk menambah di akhir file?", "Which fopen mode appends to the end of a file?"), listOf("\"r\"", "\"w\"", "\"a\"", "\"x\""), 2, t("\"a\" = append. \"w\" menghapus isi lama!", "\"a\" = append. \"w\" wipes the old contents!"))
                    output(t("Apa outputnya?", "What does it print?"), """
                        typedef struct { int x, y; } Point;
                        Point a = {2, 3};
                        Point b = a;
                        b.x = 10;
                        printf("%d %d", a.x, b.x);
                    """, "2 10", why = t("Assign struct menyalin semua field; a tidak ikut berubah.", "Assigning a struct copies every field; a doesn't change."))
                    fill(t("Tutup file setelah selesai:", "Close the file when you're done:"), "FILE *f = fopen(\"log.txt\", \"a\");\nfprintf(f, \"ok\\n\");\n___(f);", listOf("close", "fclose", "free", "fflush"), 1, t("`fclose` menutup FILE* dan menulis sisa buffer.", "`fclose` closes the FILE* and flushes its buffer."))
                    mcq(t("Kenapa `sizeof(struct {char c; int i;})` biasanya 8, bukan 5?", "Why is `sizeof(struct {char c; int i;})` usually 8, not 5?"), listOf(t("Padding agar int sejajar 4 byte", "Padding so the int is 4-byte aligned"), t("char itu 4 byte", "char is 4 bytes"), t("Ada null terminator", "There's a null terminator"), t("Bug compiler", "Compiler bug")), 0, t("Compiler menambah 3 byte padding setelah c.", "The compiler adds 3 bytes of padding after c."))
                    arrange(t("Urutan aman menulis file:", "Safe order for writing a file:"), "FILE *f = fopen(\"out.txt\", \"w\");", "if (f == NULL) return 1;", "fprintf(f, \"hi\\n\");", "fclose(f);", why = t("Buka, cek, tulis, tutup.", "Open, check, write, close."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        typedef struct { char tag; int hp; } Mob;
                        Mob m = { 'D', 50 };
                        Mob *pm = &m;
                        pm->hp /= 2;
                        printf("%c%d", m.tag, m.hp);
                    """, "D25", why = t("Lewat pointer, hp dibagi dua: 50 → 25.", "Through the pointer, hp is halved: 50 → 25."))

                    cyber {
                        blue(t("Parser file adalah permukaan serangan besar. Validasi panjang & isi setiap field sebelum dipakai, dan fuzz parser-mu (AFL++, libFuzzer).", "File parsers are a big attack surface. Validate every field's length and value before using it, and fuzz your parser (AFL++, libFuzzer)."))
                        blue(t("Buat file sementara dengan `mkstemp`, bukan nama tetap di /tmp, untuk mencegah serangan symlink.", "Create temp files with `mkstemp`, not a fixed name in /tmp, to avoid symlink attacks."))
                        red(t("Struct yang menyimpan pointer fungsi atau panjang buffer di sebelah array adalah target overflow favorit: luapkan array, timpa field berikutnya.", "Structs that keep a function pointer or a length right after an array are a favorite overflow target: overflow the array, overwrite the next field."))
                        red(t("Saat RE, pola `[rdi+8]`, `[rdi+0x10]` yang berulang biasanya tanda akses field struct. Ghidra bisa kamu ajari tipe struct-nya.", "In RE, repeated `[rdi+8]`, `[rdi+0x10]` patterns usually mean struct field access. You can teach Ghidra the struct type."))
                    }
                    source(Sources.WIKIBOOKS_C)
                    source(Sources.CPPREF_C)
                }
                lesson("c-format", t("Bug Format String", "Format String Bugs"), t("Saat printf jadi senjata", "When printf becomes a weapon"), 14) {
                    h(t("Satu baris yang berbahaya", "One dangerous line"))
                    p(t("`printf` membaca argumen sesuai jumlah `%` di string format. Kalau string format berasal dari **pengguna**, penyerang yang menentukan berapa banyak data yang dibaca dari stack.", "`printf` reads one argument per `%` in the format string. If the format string comes from the **user**, the attacker decides how much data gets read off the stack."))
                    code("c", """
                        char buf[64];
                        fgets(buf, sizeof buf, stdin);
                        printf(buf);          // ❌ BUG: input becomes the format string
                        printf("%s", buf);    // ✅ safe: input is just data
                    """)
                    h(t("Apa yang bisa dilakukan penyerang?", "What can an attacker do?"))
                    bullets(
                        t("`%x %x %x` atau `%p` → membocorkan isi stack (alamat, canary, pointer).", "`%x %x %x` or `%p` → leaks stack contents (addresses, canaries, pointers)."),
                        t("`%s` → membaca memori di alamat yang ada di stack, sering bikin crash.", "`%s` → reads memory at an address taken from the stack, often crashing."),
                        t("`%n` → **menulis** jumlah karakter yang sudah dicetak ke sebuah alamat. Inilah yang membuat bug ini bisa dieksploitasi untuk eksekusi kode.", "`%n` → **writes** the number of characters printed so far to an address. That's what makes this bug exploitable for code execution."),
                        t("`%7${'$'}p` → langsung membaca argumen ke-7 (direct parameter access).", "`%7${'$'}p` → reads the 7th argument directly (direct parameter access)."),
                    )
                    info(t("Compiler bisa memperingatkan: `gcc -Wformat -Wformat-security`. Banyak distro menjadikan ini error secara default.", "Compilers can warn: `gcc -Wformat -Wformat-security`. Many distros make it an error by default."))

                    mcq(t("Mana yang aman?", "Which one is safe?"), listOf("printf(input);", "printf(\"%s\", input);", "printf(input, 0);", "sprintf(input);"), 1, t("Format tetap, input hanya argumen.", "Fixed format; the input is just an argument."))
                    tf(t("`%n` membuat printf menulis ke memori.", "`%n` makes printf write to memory."), true, t("Ia menulis jumlah karakter yang sudah dicetak.", "It writes how many characters have been printed."))
                    mcq(t("Input `%p %p %p` ke `printf(buf)` kemungkinan akan...", "Feeding `%p %p %p` to `printf(buf)` will most likely..."), listOf(t("Mencetak teks %p apa adanya", "Print the literal text %p"), t("Membocorkan nilai dari stack", "Leak values from the stack"), t("Error kompilasi", "Fail to compile"), t("Menghapus file", "Delete a file")), 1, t("printf mengambil 'argumen' yang sebenarnya tidak ada dari stack/register.", "printf pulls 'arguments' that don't exist from the stack/registers."))
                    fill(t("Perbaiki baris ini:", "Fix this line:"), "fprintf(stderr, ___, msg);", listOf("msg", "\"%s\"", "\"%n\"", "stderr"), 1, t("Selalu beri string format literal.", "Always pass a literal format string."))
                    mcq(t("Flag gcc yang memperingatkan bug ini?", "Which gcc flag warns about this bug?"), listOf("-O3", "-Wformat-security", "-static", "-g"), 1, t("Ia menandai printf dengan format non-literal.", "It flags printf calls with a non-literal format."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        int n = 0;
                        printf("hello%n", &n);
                        printf(" %d", n);
                    """, "hello 5", why = t("%n menyimpan 5 karakter yang sudah dicetak ke n.", "%n stores the 5 characters printed so far into n."))
                    tf(t("Bocoran stack lewat format string bisa membantu melewati ASLR.", "A stack leak from a format string can help bypass ASLR."), true, t("Alamat yang bocor mengungkap base libc/binary.", "Leaked addresses reveal the libc/binary base."))
                    mcq(t("Nomor CWE untuk format string?", "Which CWE covers format strings?"), listOf("CWE-79", "CWE-134", "CWE-416", "CWE-89"), 1, t("CWE-134: Use of Externally-Controlled Format String.", "CWE-134: Use of Externally-Controlled Format String."))

                    cyber {
                        blue(t("Grep kode untuk `printf(` / `syslog(` / `fprintf(` yang argumen formatnya bukan string literal, dan aktifkan `-Werror=format-security` di CI.", "Grep your code for `printf(` / `syslog(` / `fprintf(` whose format isn't a string literal, and turn on `-Werror=format-security` in CI."))
                        blue(t("`_FORTIFY_SOURCE=2` menolak `%n` di format yang ada di memori writable.", "`_FORTIFY_SOURCE=2` rejects `%n` in format strings that live in writable memory."))
                        red(t("Di CTF, kirim `AAAA.%p.%p.%p...` lalu cari 0x41414141 untuk menemukan offset input-mu di stack.", "In CTFs, send `AAAA.%p.%p.%p...` and look for 0x41414141 to find your input's offset on the stack."))
                        red(t("pwntools punya `fmtstr_payload()` untuk membangun payload tulis-`%n` secara otomatis (hanya untuk lab/CTF legal).", "pwntools has `fmtstr_payload()` to build `%n` write payloads automatically (legal labs/CTFs only)."))
                    }
                    source(Sources.CWE)
                    source(Sources.OWASP)
                }
            }
            TrackId.PYTHON -> module(t("Lanjutan", "Advanced")) {
                lesson("py-oop", t("Class & Objek", "Classes & Objects"), t("class, __init__, self, pewarisan", "class, __init__, self, inheritance"), 14) {
                    h(t("Class = cetak biru", "A class is a blueprint"))
                    p(t("Class menggabungkan **data** (atribut) dan **perilaku** (method). Setiap objek yang dibuat dari class punya salinan atributnya sendiri.", "A class bundles **data** (attributes) and **behavior** (methods). Every object made from it gets its own copy of the attributes."))
                    code("python", """
                        class Hero:
                            def __init__(self, name, hp=100):
                                self.name = name      # attributes
                                self.hp = hp

                            def hit(self, dmg):       # a method
                                self.hp = max(0, self.hp - dmg)
                                return self.hp

                            def __repr__(self):
                                return f"Hero({self.name}, {self.hp})"

                        h = Hero("Ana")
                        h.hit(30)
                        print(h)   # Hero(Ana, 70)
                    """)
                    h(t("Pewarisan", "Inheritance"))
                    code("python", """
                        class Mage(Hero):
                            def __init__(self, name):
                                super().__init__(name, hp=60)
                                self.mana = 50

                            def hit(self, dmg):
                                return super().hit(dmg * 2)   # mages are fragile
                    """)
                    tip(t("`self` hanyalah objek itu sendiri. Python mengopernya otomatis saat kamu menulis `h.hit(30)`.", "`self` is just the object itself. Python passes it for you when you write `h.hit(30)`."))

                    mcq(t("Method yang otomatis dipanggil saat objek dibuat?", "Which method runs automatically when an object is created?"), listOf("__new_obj__", "__init__", "__start__", "constructor"), 1, t("`__init__` menyiapkan atribut awal.", "`__init__` sets up the starting attributes."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        class Counter:
                            def __init__(self):
                                self.n = 0
                            def inc(self):
                                self.n += 1
                        c = Counter()
                        c.inc(); c.inc()
                        print(c.n)
                    """, "2", why = t("inc dipanggil dua kali.", "inc is called twice."))
                    tf(t("Parameter pertama method instance biasanya bernama `self`.", "A method's first parameter is usually named `self`."), true, t("Itu konvensi, tapi semua orang memakainya.", "It's a convention, but everyone follows it."))
                    fill(t("Panggil __init__ milik parent:", "Call the parent's __init__:"), "class Mage(Hero):\n    def __init__(self, name):\n        ___().__init__(name)", listOf("self", "super", "parent", "Hero.self"), 1, t("`super()` merujuk ke class induk.", "`super()` refers to the parent class."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        class A:
                            def who(self): return "A"
                        class B(A):
                            def who(self): return "B"
                        print(B().who() + A().who())
                    """, "BA", why = t("B meng-override who; A tetap A.", "B overrides who; A stays A."))
                    mcq(t("Method yang menentukan tampilan objek di `print()`?", "Which method controls how an object looks in `print()`?"), listOf("__str__", "__len__", "__init__", "__call__"), 0, t("`__str__` (atau `__repr__` sebagai cadangan).", "`__str__` (or `__repr__` as a fallback)."))
                    mcq(t("`isinstance(Mage(\"x\"), Hero)` bernilai...", "`isinstance(Mage(\"x\"), Hero)` is..."), listOf("True", "False", "Error", "None"), 0, t("Mage adalah turunan Hero.", "Mage is a subclass of Hero."))
                    arrange(t("Susun class sederhana:", "Build a simple class:"), "class Dog:", "    def __init__(self, name):", "        self.name = name", "    def bark(self):", "        return self.name + \" says woof\"", why = t("Header class, __init__, lalu method lain.", "Class header, __init__, then the other methods."))

                    cyber {
                        blue(t("Jangan pernah `pickle.load` data yang tidak kamu percaya: unpickling bisa memanggil `__reduce__` dan mengeksekusi kode. Pakai JSON.", "Never `pickle.load` untrusted data: unpickling can call `__reduce__` and run code. Use JSON instead."))
                        blue(t("Pakai `@dataclass(frozen=True)` untuk objek konfigurasi supaya tidak bisa diubah diam-diam.", "Use `@dataclass(frozen=True)` for config objects so they can't be changed behind your back."))
                        red(t("Server-Side Template Injection di Jinja2 sering memakai rantai `__class__.__mro__` / `__subclasses__()` untuk sampai ke `os` dan menjalankan perintah.", "Jinja2 server-side template injection often walks `__class__.__mro__` / `__subclasses__()` to reach `os` and run commands."))
                        red(t("Payload pickle klasik: class dengan `__reduce__` yang mengembalikan `(os.system, (\"id\",))`. Hanya untuk lab!", "The classic pickle payload: a class whose `__reduce__` returns `(os.system, (\"id\",))`. Labs only!"))
                    }
                    source(Sources.PY_TUTORIAL)
                    source(Sources.THINK_PYTHON)
                }
                lesson("py-async", t("Async & Konkurensi", "Async & Concurrency"), t("asyncio, await, dan pemindai port cepat", "asyncio, await, and a fast port scanner"), 14) {
                    h(t("Kenapa async?", "Why async?"))
                    p(t("Program jaringan banyak *menunggu*. Dengan **asyncio**, saat satu tugas menunggu respons, tugas lain bisa jalan. Satu thread, ribuan koneksi.", "Network programs spend most of their time *waiting*. With **asyncio**, while one task waits for a reply, others keep running. One thread, thousands of connections."))
                    code("python", """
                        import asyncio

                        async def check(host, port):
                            try:
                                _, w = await asyncio.wait_for(asyncio.open_connection(host, port), 1)
                                w.close()
                                return port
                            except Exception:
                                return None

                        async def main():
                            ports = range(20, 1025)
                            res = await asyncio.gather(*(check("127.0.0.1", p) for p in ports))
                            print([p for p in res if p])

                        asyncio.run(main())
                    """)
                    bullets(
                        t("`async def` membuat coroutine; memanggilnya belum menjalankannya.", "`async def` makes a coroutine; calling it doesn't run it yet."),
                        t("`await` menyerahkan kontrol sampai hasilnya siap.", "`await` hands back control until the result is ready."),
                        t("`asyncio.gather` menjalankan banyak coroutine bersamaan.", "`asyncio.gather` runs many coroutines at once."),
                    )
                    warn(t("Jangan memanggil fungsi blocking (`time.sleep`, `requests.get`) di dalam coroutine; pakai `await asyncio.sleep` atau library async.", "Don't call blocking functions (`time.sleep`, `requests.get`) inside a coroutine; use `await asyncio.sleep` or an async library."))

                    mcq(t("Kata kunci untuk menunggu coroutine?", "Which keyword waits for a coroutine?"), listOf("wait", "await", "yield", "defer"), 1, t("`await coro()`.", "`await coro()`."))
                    tf(t("Memanggil `fetch()` dari `async def fetch()` langsung menjalankan isinya.", "Calling `fetch()` from `async def fetch()` runs its body immediately."), false, t("Ia hanya membuat objek coroutine; harus di-await atau dijadwalkan.", "It just creates a coroutine object; it must be awaited or scheduled."))
                    mcq(t("Fungsi untuk menjalankan coroutine utama dari kode biasa?", "Which function starts the main coroutine from normal code?"), listOf("asyncio.start()", "asyncio.run()", "await main()", "main().go()"), 1, t("`asyncio.run(main())`.", "`asyncio.run(main())`."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        import asyncio
                        async def double(x):
                            await asyncio.sleep(0)
                            return x * 2
                        async def main():
                            print(await asyncio.gather(double(1), double(2)))
                        asyncio.run(main())
                    """, "[2, 4]", why = t("gather mengembalikan hasil sesuai urutan argumen.", "gather returns results in argument order."))
                    fill(t("Tidur tanpa memblokir event loop:", "Sleep without blocking the event loop:"), "async def tick():\n    await ___(1)", listOf("time.sleep", "asyncio.sleep", "sleep_async", "os.wait"), 1, t("`asyncio.sleep` menyerahkan kontrol.", "`asyncio.sleep` yields control."))
                    mcq(t("Async paling cocok untuk pekerjaan...", "Async fits best for work that is..."), listOf(t("I/O-bound (jaringan, disk)", "I/O-bound (network, disk)"), t("CPU-bound berat", "Heavy CPU-bound"), t("Grafis 3D", "3D graphics"), t("Tidak ada", "None of these")), 0, t("Untuk kerja CPU berat, pakai multiprocessing.", "For heavy CPU work, use multiprocessing."))
                    tf(t("`asyncio.wait_for(coro, 1)` membatalkan coro jika lebih dari 1 detik.", "`asyncio.wait_for(coro, 1)` cancels coro if it takes over 1 second."), true, t("Ia melempar TimeoutError.", "It raises TimeoutError."))
                    arrange(t("Susun program async minimal:", "Build a minimal async program:"), "import asyncio", "async def main():", "    await asyncio.sleep(1)", "    print(\"done\")", "asyncio.run(main())", why = t("Import, definisikan main, lalu jalankan.", "Import, define main, then run it."))

                    cyber {
                        blue(t("Batasi konkurensi dengan `asyncio.Semaphore` supaya alatmu tidak membanjiri jaringan sendiri dan memicu IDS.", "Cap concurrency with `asyncio.Semaphore` so your tool doesn't flood your own network and trip the IDS."))
                        blue(t("Log rate koneksi per IP: lonjakan SYN ke banyak port dari satu sumber adalah tanda klasik pemindaian.", "Log connection rates per IP: a burst of SYNs to many ports from one source is a classic scan signature."))
                        red(t("Scapy (`pip install scapy`) bisa membuat paket mentah, misalnya SYN scan; butuh root. Pakai hanya di jaringan milikmu atau lab.", "Scapy (`pip install scapy`) builds raw packets, e.g. SYN scans; it needs root. Use it only on your own network or a lab."))
                        red(t("Pemindai async di atas adalah 'connect scan': ia menyelesaikan handshake, jadi lebih mudah tercatat log dibanding SYN scan.", "The async scanner above is a 'connect scan': it completes the handshake, so it's easier to spot in logs than a SYN scan."))
                    }
                    source(Sources.PY_TUTORIAL)
                }
            }
            TrackId.RUST -> module(t("Lanjutan", "Advanced")) {
                lesson("rs-traits", t("Trait & Generic", "Traits & Generics"), t("Perilaku bersama dan kode yang dipakai ulang", "Shared behavior and reusable code"), 15) {
                    h(t("Trait = kontrak perilaku", "A trait is a behavior contract"))
                    p(t("**Trait** mendefinisikan method yang wajib dimiliki sebuah tipe, mirip interface. **Generic** membuat fungsi bekerja untuk banyak tipe sekaligus, dengan batas (*bound*) trait.", "A **trait** defines methods a type must have, like an interface. **Generics** let one function work for many types, limited by trait *bounds*."))
                    code("rust", """
                        trait Attack {
                            fn damage(&self) -> u32;
                            fn shout(&self) -> String { String::from("Hyah!") } // default
                        }

                        struct Knight { str_: u32 }
                        struct Dragon;

                        impl Attack for Knight { fn damage(&self) -> u32 { self.str_ * 2 } }
                        impl Attack for Dragon {
                            fn damage(&self) -> u32 { 50 }
                            fn shout(&self) -> String { "ROAR".into() }
                        }

                        fn total<T: Attack>(units: &[T]) -> u32 {
                            units.iter().map(|u| u.damage()).sum()
                        }
                    """)
                    h(t("Generic statis vs dyn", "Static generics vs dyn"))
                    p(t("`fn f<T: Attack>(x: T)` dibuat ulang untuk tiap tipe (cepat, *monomorphization*). `Box<dyn Attack>` memilih method saat runtime lewat vtable, sehingga satu Vec bisa berisi Knight dan Dragon.", "`fn f<T: Attack>(x: T)` gets compiled once per type (fast, *monomorphization*). `Box<dyn Attack>` picks the method at runtime through a vtable, so one Vec can hold both Knights and Dragons."))
                    code("rust", """
                        let army: Vec<Box<dyn Attack>> = vec![Box::new(Knight { str_: 5 }), Box::new(Dragon)];
                        for u in &army { println!("{} {}", u.shout(), u.damage()); }
                    """)

                    mcq(t("Kata kunci untuk mengimplementasi trait?", "Which keyword implements a trait?"), listOf("extends", "impl", "implements", "trait for"), 1, t("`impl Trait for Type`.", "`impl Trait for Type`."))
                    tf(t("Trait boleh punya implementasi method default.", "A trait can provide default method implementations."), true, t("Seperti `shout` di contoh.", "Like `shout` in the example."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        trait Area { fn area(&self) -> u32; }
                        struct Sq(u32);
                        impl Area for Sq { fn area(&self) -> u32 { self.0 * self.0 } }
                        fn main() { println!("{}", Sq(4).area()); }
                    """, "16", why = "4 × 4 = 16.")
                    fill(t("Batasi T supaya bisa dicetak dengan {}:", "Bound T so it can be printed with {}:"), "fn show<T: ___>(x: T) { println!(\"{}\", x); }", listOf("Debug", "Display", "Clone", "Copy"), 1, t("`{}` butuh Display; `{:?}` butuh Debug.", "`{}` needs Display; `{:?}` needs Debug."))
                    mcq(t("`Vec<Box<dyn Attack>>` memungkinkan...", "`Vec<Box<dyn Attack>>` lets you..."), listOf(t("Menyimpan tipe berbeda yang sama-sama punya trait Attack", "Store different types that all implement Attack"), t("Menghindari heap", "Avoid the heap"), t("Mempercepat kompilasi", "Compile faster"), t("Melewati borrow checker", "Skip the borrow checker")), 0, t("Dispatch dinamis lewat vtable.", "Dynamic dispatch through a vtable."))
                    mcq(t("Atribut untuk membuat implementasi Debug otomatis?", "Which attribute auto-implements Debug?"), listOf("#[derive(Debug)]", "#[impl(Debug)]", "#[debug]", "use Debug;"), 0, t("`derive` membuat kode impl untukmu.", "`derive` writes the impl for you."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        fn biggest<T: PartialOrd + Copy>(xs: &[T]) -> T {
                            let mut m = xs[0];
                            for &x in xs { if x > m { m = x; } }
                            m
                        }
                        fn main() { println!("{}", biggest(&[3, 9, 2])); }
                    """, "9", why = t("Fungsi generic yang sama juga jalan untuk f64 atau char.", "The same generic function also works for f64 or char."))
                    tf(t("Generic dengan `<T: Trait>` biasanya lebih lambat daripada `dyn Trait`.", "Generics with `<T: Trait>` are usually slower than `dyn Trait`."), false, t("Sebaliknya: generic di-monomorphize, tanpa lookup vtable.", "The opposite: generics get monomorphized, with no vtable lookup."))

                    cyber {
                        blue(t("Bungkus nilai sensitif dalam tipe baru (newtype) yang tidak meng-`derive(Debug)`, supaya password tidak bocor ke log. Crate `secrecy` melakukan ini dan menghapus memori saat drop.", "Wrap secrets in a newtype that doesn't `derive(Debug)`, so passwords don't leak into logs. The `secrecy` crate does this and wipes memory on drop."))
                        blue(t("Gunakan tipe untuk memaksa validasi: misalnya `struct SafePath(PathBuf)` yang hanya bisa dibuat lewat fungsi yang menolak `..`.", "Use types to force validation: e.g. a `struct SafePath(PathBuf)` that can only be created by a function that rejects `..`."))
                        red(t("Saat me-reverse biner Rust, generic menghasilkan banyak salinan fungsi dengan nama ter-mangle panjang; `rustfilt` membantu membacanya.", "When reversing Rust binaries, generics produce many copies of a function with long mangled names; `rustfilt` helps decode them."))
                        red(t("`dyn Trait` muncul sebagai pointer ganda (data + vtable). Mengenali vtable membantu memetakan method di Ghidra.", "`dyn Trait` shows up as a fat pointer (data + vtable). Spotting vtables helps map methods in Ghidra."))
                    }
                    source(Sources.RUST_BOOK)
                    source(Sources.RUST_BY_EXAMPLE)
                }
                lesson("rs-concurrency", t("Thread, Arc & Mutex", "Threads, Arc & Mutex"), t("Konkurensi tanpa takut, plus sekilas unsafe", "Fearless concurrency, plus a peek at unsafe"), 15) {
                    h(t("Thread di Rust", "Threads in Rust"))
                    p(t("Aturan ownership yang sama yang mencegah use-after-free juga mencegah **data race**. Kalau kode thread-mu tidak aman, ia tidak akan terkompilasi.", "The same ownership rules that stop use-after-free also stop **data races**. If your threaded code isn't safe, it won't compile."))
                    code("rust", """
                        use std::sync::{Arc, Mutex};
                        use std::thread;

                        let coins = Arc::new(Mutex::new(0));
                        let mut handles = vec![];
                        for _ in 0..4 {
                            let c = Arc::clone(&coins);
                            handles.push(thread::spawn(move || {
                                *c.lock().unwrap() += 10;
                            }));
                        }
                        for h in handles { h.join().unwrap(); }
                        println!("{}", *coins.lock().unwrap()); // 40
                    """)
                    bullets(
                        t("`thread::spawn(move || ...)` memindahkan data yang dipakai ke thread baru.", "`thread::spawn(move || ...)` moves the data it uses into the new thread."),
                        t("`Arc` = reference counting yang aman antar thread.", "`Arc` = reference counting that's safe across threads."),
                        t("`Mutex` = hanya satu thread yang boleh mengubah data pada satu waktu.", "`Mutex` = only one thread may change the data at a time."),
                        t("`join()` menunggu thread selesai.", "`join()` waits for a thread to finish."),
                    )
                    h(t("Sekilas `unsafe`", "A peek at `unsafe`"))
                    p(t("`unsafe { ... }` membuka 5 kemampuan ekstra, misalnya dereference raw pointer dan memanggil fungsi C. Compiler berhenti menjamin keamanan memori di blok itu, jadi kamu yang bertanggung jawab.", "`unsafe { ... }` unlocks 5 extra powers, like dereferencing raw pointers and calling C functions. The compiler stops guaranteeing memory safety in that block, so it's on you."))

                    mcq(t("Tipe untuk berbagi kepemilikan antar thread?", "Which type shares ownership across threads?"), listOf("Rc", "Arc", "Box", "Cell"), 1, t("Rc tidak thread-safe; Arc memakai counter atomik.", "Rc isn't thread-safe; Arc uses an atomic counter."))
                    tf(t("Rust menangkap data race saat kompilasi.", "Rust catches data races at compile time."), true, t("Lewat trait Send/Sync dan aturan borrow.", "Through the Send/Sync traits and borrow rules."))
                    fill(t("Pindahkan v ke dalam thread:", "Move v into the thread:"), "let v = vec![1, 2, 3];\nthread::spawn(___ || println!(\"{:?}\", v));", listOf("ref", "move", "copy", "async"), 1, t("`move` membuat closure memiliki v.", "`move` makes the closure own v."))
                    mcq(t("Apa yang dilakukan `.lock()` pada Mutex?", "What does `.lock()` do on a Mutex?"), listOf(t("Menghapus data", "Deletes the data"), t("Menunggu lalu memberi akses eksklusif", "Waits, then gives exclusive access"), t("Membuat salinan", "Makes a copy"), t("Membuat thread baru", "Starts a thread")), 1, t("Guard-nya otomatis melepas kunci saat di-drop.", "The guard releases the lock automatically when dropped."))
                    output(t("Apa outputnya?", "What does it print?"), """
                        use std::thread;
                        fn main() {
                            let h = thread::spawn(|| 6 * 7);
                            println!("{}", h.join().unwrap());
                        }
                    """, "42", why = t("join mengembalikan nilai return thread.", "join returns the thread's return value."))
                    tf(t("Di dalam blok `unsafe`, borrow checker berhenti total.", "Inside an `unsafe` block, the borrow checker turns off completely."), false, t("Borrow checker tetap jalan; unsafe hanya membuka 5 kemampuan tambahan.", "It still runs; unsafe only unlocks 5 extra powers."))
                    mcq(t("Dua thread saling menunggu lock milik yang lain disebut...", "Two threads each waiting on the other's lock is called..."), listOf("Data race", "Deadlock", "Overflow", "Panic"), 1, t("Rust mencegah data race, tapi deadlock masih mungkin.", "Rust prevents data races, but deadlocks can still happen."))
                    arrange(t("Susun pola spawn lalu join:", "Build the spawn-then-join pattern:"), "let h = thread::spawn(|| {", "    println!(\"working\");", "});", "h.join().unwrap();", why = t("Spawn thread, lalu tunggu ia selesai.", "Spawn the thread, then wait for it."))

                    cyber {
                        blue(t("Audit setiap blok `unsafe` lebih dulu saat review; tool `cargo geiger` menghitung berapa banyak unsafe di dependensimu.", "Review every `unsafe` block first; `cargo geiger` counts how much unsafe your dependencies use."))
                        blue(t("Pakai `cargo audit` di CI untuk menangkap crate dengan CVE yang diketahui.", "Run `cargo audit` in CI to catch crates with known CVEs."))
                        red(t("Bug memori di program Rust hampir selalu ada di dalam `unsafe` atau di kode C lewat FFI; di situlah tempat mencari.", "Memory bugs in Rust programs almost always live in `unsafe` or in C code behind FFI; that's where to look."))
                        red(t("Race condition logika (TOCTOU, misalnya cek file lalu buka) tetap mungkin di Rust, karena compiler hanya mencegah data race di memori.", "Logic race conditions (TOCTOU, like check-a-file-then-open-it) are still possible in Rust, because the compiler only prevents in-memory data races."))
                    }
                    source(Sources.RUST_BOOK)
                    source(Sources.RUSTLINGS)
                }
            }
            TrackId.ASM -> module(t("RE Lanjutan", "Advanced RE")) {
                lesson("asm-elf", t("Format ELF & PE", "ELF & PE Files"), t("Header, section, entry point, dan proteksi", "Headers, sections, entry point, and protections"), 15) {
                    h(t("Executable punya struktur", "Executables have structure"))
                    p(t("Linux memakai **ELF**, Windows memakai **PE**. Keduanya diawali *magic bytes*, lalu header yang memberi tahu loader di mana kode, data, dan **entry point** berada.", "Linux uses **ELF**, Windows uses **PE**. Both start with *magic bytes*, then headers that tell the loader where the code, data, and **entry point** are."))
                    bullets(
                        t("ELF diawali `7F 45 4C 46` (\\x7fELF). PE diawali `4D 5A` (\"MZ\").", "ELF starts with `7F 45 4C 46` (\\x7fELF). PE starts with `4D 5A` (\"MZ\")."),
                        t("`.text` = kode, `.data` = data global yang diinisialisasi, `.bss` = global bernilai nol, `.rodata` = konstanta & string.", "`.text` = code, `.data` = initialized globals, `.bss` = zeroed globals, `.rodata` = constants & strings."),
                        t("PLT/GOT (ELF) dan Import Table (PE) menghubungkan program ke fungsi library seperti `printf`.", "PLT/GOT (ELF) and the Import Table (PE) link the program to library functions like `printf`."),
                    )
                    code("bash", """
                        readelf -h ./app        # header: type, arch, entry point
                        readelf -S ./app        # list sections
                        objdump -d -j .text ./app | head
                        checksec --file=./app   # NX, PIE, canary, RELRO
                    """)
                    info(t("Proteksi umum: **NX** (stack tidak bisa dieksekusi), **PIE + ASLR** (alamat acak), **stack canary**, **RELRO** (GOT jadi read-only).", "Common protections: **NX** (non-executable stack), **PIE + ASLR** (random addresses), **stack canaries**, **RELRO** (read-only GOT)."))

                    mcq(t("4 byte pertama file ELF?", "First 4 bytes of an ELF file?"), listOf("4D 5A 90 00", "7F 45 4C 46", "50 4B 03 04", "CA FE BA BE"), 1, t("0x7F lalu 'E' 'L' 'F'.", "0x7F followed by 'E' 'L' 'F'."))
                    mcq(t("Section yang berisi kode yang dieksekusi?", "Which section holds the executable code?"), listOf(".data", ".bss", ".text", ".rodata"), 2, t("`.text` = instruksi mesin.", "`.text` = machine instructions."))
                    tf(t("String literal seperti \"Password:\" biasanya ada di `.rodata`.", "String literals like \"Password:\" usually live in `.rodata`."), true, t("Data read-only, itulah kenapa `strings` menemukannya.", "Read-only data, which is why `strings` finds them."))
                    fill(t("Lihat entry point di header ELF:", "See the entry point in the ELF header:"), "readelf ___ ./app", listOf("-h", "-s", "-x", "-p"), 0, t("`-h` = file header.", "`-h` = file header."))
                    mcq(t("Proteksi yang membuat stack tidak bisa dieksekusi?", "Which protection makes the stack non-executable?"), listOf("NX / DEP", "PIE", "RELRO", "Canary"), 0, t("NX (Linux) / DEP (Windows).", "NX (Linux) / DEP (Windows)."))
                    mcq(t("Di PE, daftar fungsi DLL yang dipakai program ada di...", "In a PE, the list of DLL functions a program uses is in the..."), listOf(t("Import Address Table", "Import Address Table"), ".bss", t("Stack", "Stack"), t("Resource section", "Resource section")), 0, t("IAT sering mengungkap niat malware (misalnya VirtualAlloc, CreateRemoteThread).", "The IAT often reveals malware intent (e.g. VirtualAlloc, CreateRemoteThread)."))
                    output(t("Header byte `4D 5A` dalam ASCII adalah?", "What are header bytes `4D 5A` in ASCII?"), "4D 5A", "MZ", "mz", why = t("0x4D = 'M', 0x5A = 'Z' (Mark Zbikowski).", "0x4D = 'M', 0x5A = 'Z' (Mark Zbikowski)."))
                    tf(t("Dengan PIE + ASLR, alamat fungsi berubah setiap kali program dijalankan.", "With PIE + ASLR, function addresses change on every run."), true, t("Makanya exploit butuh kebocoran alamat dulu.", "That's why exploits need an address leak first."))

                    cyber {
                        blue(t("Jalankan `checksec` di CI untuk biner rilis; gagal-kan build kalau NX, PIE, canary, atau full RELRO hilang.", "Run `checksec` in CI on release binaries; fail the build if NX, PIE, canaries, or full RELRO are missing."))
                        blue(t("Import hash (imphash) dari IAT PE dipakai untuk mengelompokkan sampel malware yang mirip.", "The import hash (imphash) of a PE's IAT is used to cluster similar malware samples."))
                        red(t("Partial RELRO berarti GOT masih bisa ditulis: menimpa entri GOT (misalnya `puts` → `system`) adalah teknik CTF klasik.", "Partial RELRO means the GOT is still writable: overwriting a GOT entry (e.g. `puts` → `system`) is a classic CTF technique."))
                        red(t("Section dengan nama aneh (`UPX0`, `.vmp0`) atau entropi tinggi adalah tanda biner di-pack.", "Sections with odd names (`UPX0`, `.vmp0`) or high entropy are a sign the binary is packed."))
                    }
                    source(Sources.RE4B)
                    source(Sources.GHIDRA)
                }
                lesson("asm-antidebug", t("Anti-Debug & Unpacking", "Anti-Debugging & Unpacking"), t("Trik malware bersembunyi dan cara membongkarnya", "How malware hides and how to peel it open"), 15) {
                    h(t("Malware tidak suka diawasi", "Malware doesn't like being watched"))
                    p(t("Banyak sampel mengecek apakah sedang di-debug atau berjalan di VM, lalu berperilaku 'baik' atau langsung keluar. Mengenali trik ini membuatmu bisa mem-bypass-nya.", "Lots of samples check whether they're being debugged or running in a VM, then act 'innocent' or just exit. Recognizing the tricks lets you bypass them."))
                    bullets(
                        t("Windows: `IsDebuggerPresent()`, `CheckRemoteDebuggerPresent`, flag `BeingDebugged` di PEB.", "Windows: `IsDebuggerPresent()`, `CheckRemoteDebuggerPresent`, the PEB `BeingDebugged` flag."),
                        t("Linux: `ptrace(PTRACE_TRACEME)` gagal kalau sudah ada debugger; cek `TracerPid` di `/proc/self/status`.", "Linux: `ptrace(PTRACE_TRACEME)` fails if a debugger is already attached; check `TracerPid` in `/proc/self/status`."),
                        t("Timing: `rdtsc` sebelum & sesudah; kalau terlalu lama, pasti ada yang single-step.", "Timing: `rdtsc` before & after; if it took too long, someone is single-stepping."),
                        t("Breakpoint scan: mencari byte `0xCC` (int3) di kodenya sendiri.", "Breakpoint scan: searching its own code for `0xCC` (int3) bytes."),
                    )
                    code("asm", """
                        call  IsDebuggerPresent
                        test  eax, eax
                        jnz   .exit_quietly     ; patch to jz / nops, or set eax=0 in the debugger
                    """)
                    h(t("Unpacking", "Unpacking"))
                    p(t("Packer (UPX, atau buatan sendiri) mengompres/enkripsi kode asli. Saat jalan, *stub* membongkarnya ke memori lalu lompat ke **OEP** (original entry point). Strategi umum: jalankan di debugger sampai lompatan jauh ke region baru, lalu dump memori.", "Packers (UPX, or custom ones) compress/encrypt the real code. At runtime a *stub* unpacks it into memory, then jumps to the **OEP** (original entry point). The usual approach: run it in a debugger until the long jump into a new region, then dump memory."))
                    tip(t("UPX standar bisa dibuka langsung dengan `upx -d sample`. Kalau gagal, header UPX-nya mungkin sengaja dirusak.", "Standard UPX unpacks with `upx -d sample`. If that fails, the UPX header was probably tampered with."))

                    mcq(t("API Windows paling sederhana untuk mendeteksi debugger?", "The simplest Windows API for detecting a debugger?"), listOf("GetTickCount", "IsDebuggerPresent", "VirtualAlloc", "CreateFile"), 1, t("Ia membaca flag BeingDebugged di PEB.", "It reads the BeingDebugged flag in the PEB."))
                    tf(t("Di Linux, sebuah proses hanya bisa di-ptrace oleh satu tracer sekaligus.", "On Linux, a process can only be ptraced by one tracer at a time."), true, t("Makanya PTRACE_TRACEME gagal jika debugger sudah menempel.", "That's why PTRACE_TRACEME fails if a debugger is already attached."))
                    mcq(t("OEP adalah singkatan dari...", "OEP stands for..."), listOf("Original Entry Point", "Object Export Pointer", "Opcode Execution Path", "Offset End Pointer"), 0, t("Alamat awal kode asli setelah dibongkar.", "Where the real code starts once unpacked."))
                    fill(t("Bongkar biner UPX standar:", "Unpack a standard UPX binary:"), "upx ___ sample.exe", listOf("-d", "-9", "-x", "--pack"), 0, t("`-d` = decompress.", "`-d` = decompress."))
                    mcq(t("Instruksi yang membaca time-stamp counter CPU?", "Which instruction reads the CPU time-stamp counter?"), listOf("cpuid", "rdtsc", "int3", "syscall"), 1, t("Selisih rdtsc yang besar = ada yang single-step.", "A big rdtsc delta = someone is single-stepping."))
                    output(t("Byte opcode breakpoint software (int3), format 0x..?", "What's the software breakpoint (int3) opcode byte, format 0x..?"), "int3", "0xCC", "0xcc", "CC", "cc", why = t("Debugger menimpa byte instruksi dengan 0xCC.", "Debuggers overwrite an instruction byte with 0xCC."))
                    tf(t("Entropi tinggi di sebuah section adalah tanda data terkompresi atau terenkripsi.", "High entropy in a section is a sign of compressed or encrypted data."), true, t("Kode biasa punya entropi lebih rendah (~5-6 bit/byte).", "Normal code has lower entropy (~5-6 bits/byte)."))
                    arrange(t("Bypass cek debugger dengan patch:", "Bypass a debugger check by patching:"), "call IsDebuggerPresent", "test eax, eax", "jz .continue_normally", why = t("Membalik jnz jadi jz membuat jalur 'normal' diambil saat di-debug.", "Flipping jnz to jz takes the 'normal' path while debugged."))

                    cyber {
                        blue(t("Panggilan anti-debug & cek VM (string seperti \"VBoxService\", \"vmtoolsd\") adalah indikator bagus untuk aturan YARA dan sandbox.", "Anti-debug calls & VM checks (strings like \"VBoxService\", \"vmtoolsd\") make great indicators for YARA rules and sandboxes."))
                        blue(t("Sandbox modern menyembunyikan artefak VM dan memalsukan waktu supaya malware tetap 'beraksi' saat dianalisis.", "Modern sandboxes hide VM artifacts and fake the clock so malware still 'acts' while being analyzed."))
                        red(t("Plugin seperti ScyllaHide (x64dbg) menyembunyikan debugger dari puluhan trik sekaligus.", "Plugins like ScyllaHide (x64dbg) hide the debugger from dozens of tricks at once."))
                        red(t("Selalu analisis di VM terisolasi dengan snapshot. Malware yang mendeteksi VM mungkin tetap merusak, jadi jangan pernah di mesin utama.", "Always analyze in an isolated VM with snapshots. Malware that detects VMs can still do damage, so never on your main machine."))
                    }
                    source(Sources.RE4B)
                    source(Sources.MITRE_ATTACK)
                }
            }
        }
    }
}
