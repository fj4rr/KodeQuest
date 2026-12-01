package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

val RustTrack = Track(
    id = TrackId.RUST,
    title = "Rust",
    tagline = "Secepat C, seaman bahasa modern",
    description = "Rust mencegah bug memori seperti use-after-free dan data race saat kompilasi lewat sistem ownership. Dipakai di kernel Linux, Android, Windows, dan banyak tools keamanan modern.",
    icon = "Rs",
    sources = listOf(Sources.RUST_BOOK, Sources.RUST_BY_EXAMPLE, Sources.RUSTLINGS, Sources.CWE),
    modules = listOf(
        module("Memulai Rust") {
            lesson("rs-hello", "Halo, Rust!", "Cargo, main, let, dan mut", 8) {
                h("Ekosistem Rust")
                p("Rust dipasang lewat **rustup**. Proyek dikelola **Cargo**: membuat proyek, mengunduh dependensi (*crate*), build, test, dan menjalankan.")
                code("bash", """
                    cargo new halo
                    cd halo
                    cargo run
                """)
                code("rust", """
                    fn main() {
                        let nama = "Ferris";        // immutable secara default
                        let mut level = 1;          // mut = boleh diubah
                        level += 1;
                        println!("{nama} naik ke level {level}!");
                    }
                """, "src/main.rs")
                bullets(
                    "`println!` adalah **macro** (ditandai `!`), bukan fungsi biasa.",
                    "Variabel **immutable** secara default: aman dan mudah dipahami.",
                    "Shadowing: `let x = x + 1;` membuat variabel baru bernama sama.",
                )
                tip("`cargo clippy` memberi saran gaya dan bug, `cargo fmt` merapikan kode. Biasakan keduanya.")
                fun_("Maskot Rust adalah kepiting bernama **Ferris**. Penggemar Rust disebut *Rustacean*.")
                video("5C_HPTJg5ek", "Rust in 100 Seconds", "Fireship")
                video("MsocPEZBd-M", "Rust Programming Course for Beginners", "freeCodeCamp.org")

                mcq("Kata kunci agar variabel bisa diubah?", listOf("var", "mut", "mutable", "let!"), 1, "`let mut x`.")
                tf("Variabel Rust immutable secara default.", true, "Harus menulis `mut` agar bisa diubah.")
                mcq("Tanda `!` pada `println!` berarti...", listOf("Fungsi berbahaya", "Macro", "Negasi", "Wajib dipanggil"), 1, "Macro dieksekusi saat kompilasi.")
                fill("Buat proyek baru:", "cargo ___ proyekku", listOf("init-project", "new", "make", "create"), 1, "`cargo new`.")
                output("Apa output-nya?", """
                    let x = 5;
                    let x = x * 2;
                    println!("{x}");
                """, "10", why = "Shadowing membuat x baru bernilai 10.")

                cyber {
                    blue("Microsoft dan Google melaporkan sekitar 70% kerentanan serius di produk mereka adalah bug keamanan memori. Rust menghilangkan sebagian besar kelas bug ini di kode safe.")
                    red("Tools ofensif modern juga banyak ditulis dalam Rust (misalnya RustScan, feroxbuster) karena cepat dan menghasilkan satu binary statis yang mudah dipindahkan.")
                }
                source(Sources.RUST_BOOK)
            }

            lesson("rs-basics", "Tipe & Alur Kontrol", "Tipe skalar, if sebagai ekspresi, loop", 10) {
                h("Tipe skalar")
                code("rust", """
                    let a: i32 = -42;      // signed 32-bit
                    let b: u8 = 255;       // unsigned 8-bit
                    let c: f64 = 3.14;
                    let d: bool = true;
                    let e: char = '🦀';    // 4 byte, Unicode
                """)
                p("Di mode debug, overflow integer menyebabkan **panic**. Di mode release, nilainya wrap. Gunakan `checked_add`, `wrapping_add`, atau `saturating_add` agar niatmu eksplisit.")
                h("if adalah ekspresi")
                code("rust", """
                    let skor = 88;
                    let grade = if skor >= 90 { "A" } else { "B" };
                """)
                h("Tiga jenis loop")
                code("rust", """
                    let mut n = 0;
                    let hasil = loop {
                        n += 1;
                        if n == 5 { break n * 10; }   // loop bisa mengembalikan nilai
                    };

                    while n > 0 { n -= 1; }

                    for i in 0..3 { println!("{i}"); }      // 0 1 2
                    for i in (1..=3).rev() { println!("{i}"); } // 3 2 1
                """)

                mcq("Rentang `1..=3` berisi...", listOf("1, 2", "1, 2, 3", "0, 1, 2, 3", "2, 3"), 1, "`..=` inklusif.")
                output("Apa output-nya?", """
                    let x = if 3 > 2 { 10 } else { 20 };
                    println!("{x}");
                """, "10", why = "if adalah ekspresi bernilai 10.")
                tf("Pada build debug, overflow `u8` memicu panic.", true, "Debug build mengaktifkan overflow check.")
                fill("Penjumlahan yang tidak pernah panic dan mentok di batas:", "let x: u8 = 250;\nlet y = x.___(10); // 255", listOf("checked_add", "wrapping_add", "saturating_add", "add"), 2, "saturating_add mentok di 255.")
                output("Apa output-nya?", """
                    let mut n = 0;
                    let r = loop { n += 2; if n > 5 { break n; } };
                    println!("{r}");
                """, "6", why = "n: 2, 4, 6 → berhenti di 6.")

                cyber {
                    blue("Fungsi `checked_*` memaksa kamu menangani overflow secara eksplisit, mencegah CWE-190 yang sering terjadi di C saat menghitung panjang buffer.")
                    red("Di build release, overflow wrap tanpa panic. Saat audit kode Rust, cari aritmetika ukuran/indeks yang tidak memakai checked math.")
                }
                source(Sources.RUST_BOOK); source(Sources.RUST_BY_EXAMPLE)
            }
        },

        module("Ownership: Jantung Rust") {
            lesson("rs-ownership", "Ownership", "Move, Copy, dan drop", 15) {
                h("Tiga aturan ownership")
                bullets(
                    "Setiap nilai punya satu **owner**.",
                    "Hanya boleh ada **satu owner** pada satu waktu.",
                    "Saat owner keluar dari scope, nilai di-**drop** (memori dibebaskan).",
                )
                code("rust", """
                    let s1 = String::from("halo");  // data teks ada di heap
                    let s2 = s1;                     // ownership PINDAH (move) ke s2
                    // println!("{s1}");  // ERROR: s1 sudah tidak valid
                    println!("{s2}");
                """)
                visual(VisualKind.RUST_OWNERSHIP)
                p("Kenapa move? Kalau `s1` dan `s2` sama-sama menunjuk heap yang sama, keduanya akan mencoba membebaskannya saat keluar scope: **double free**. Rust mencegahnya saat kompilasi.")
                h("Copy vs Clone")
                code("rust", """
                    let a = 5;
                    let b = a;          // i32 adalah Copy: a tetap valid
                    let s = String::from("x");
                    let t = s.clone();  // salinan heap eksplisit (mahal)
                """)
                h("Ownership dan fungsi")
                code("rust", """
                    fn ambil(s: String) { println!("{s}"); } // s di-drop di sini
                    let teks = String::from("hai");
                    ambil(teks);
                    // teks tidak bisa dipakai lagi
                """)
                video("79phqVpE7cU", "Rust: What is Ownership and Borrowing?", "YouTube")

                tf("Setelah `let s2 = s1;` (String), s1 masih bisa dipakai.", false, "String di-move, s1 tidak valid.")
                mcq("Tipe mana yang Copy?", listOf("String", "Vec<i32>", "i32", "Box<i32>"), 2, "Tipe skalar sederhana mengimplementasikan Copy.")
                mcq("Masalah apa yang dicegah aturan move?", listOf("Integer overflow", "Double free", "SQL injection", "Deadlock"), 1, "Hanya satu owner yang akan membebaskan memori.")
                fill("Salin isi String secara eksplisit:", "let a = String::from(\"x\");\nlet b = a.___();", listOf("copy", "clone", "dup", "to_owned_ref"), 1, "`.clone()` menyalin data heap.")
                output("Apa output-nya?", """
                    let a = 7;
                    let b = a;
                    println!("{}", a + b);
                """, "14", why = "i32 adalah Copy, a tetap bisa dipakai.")

                cyber {
                    blue("Ownership menghapus CWE-415 (Double Free) dan CWE-416 (Use After Free) di kode safe, dua kelas bug yang sering dieksploitasi di browser dan kernel.")
                    red("Bug memori di Rust biasanya bersembunyi di blok `unsafe` atau di FFI ke C. Saat audit, cari `unsafe`, `transmute`, dan raw pointer.")
                }
                source(Sources.RUST_BOOK); source(Sources.CWE)
            }

            lesson("rs-borrowing", "Borrowing & Slice", "&, &mut, dan aturan peminjaman", 14) {
                h("Meminjam tanpa mengambil")
                code("rust", """
                    fn panjang(s: &String) -> usize { s.len() }   // pinjam baca

                    fn tambah_seru(s: &mut String) { s.push('!'); } // pinjam tulis

                    let mut teks = String::from("hai");
                    let n = panjang(&teks);
                    tambah_seru(&mut teks);
                """)
                h("Aturan borrow checker")
                bullets(
                    "Boleh **banyak** referensi `&T` sekaligus, ATAU",
                    "Tepat **satu** referensi `&mut T`, tidak keduanya.",
                    "Referensi harus selalu valid (tidak boleh *dangling*).",
                )
                p("Aturan ini mencegah **data race** saat kompilasi: tidak mungkin satu bagian kode membaca sementara bagian lain menulis data yang sama.")
                code("rust", """
                    let mut v = vec![1, 2, 3];
                    let pertama = &v[0];
                    // v.push(4);  // ERROR: push bisa memindah buffer, pertama jadi dangling
                    println!("{pertama}");
                """)
                h("Slice")
                code("rust", """
                    let s = String::from("reverse engineering");
                    let kata1: &str = &s[0..7];      // "reverse"
                    let arr = [1, 2, 3, 4];
                    let tengah: &[i32] = &arr[1..3]; // [2, 3]
                """)
                visual(VisualKind.RUST_OWNERSHIP)

                mcq("Berapa `&mut` aktif yang boleh ada untuk satu data pada satu waktu?", listOf("0", "1", "2", "Tak terbatas"), 1, "Hanya satu mutable borrow.")
                tf("Kamu boleh punya &T dan &mut T ke data yang sama secara bersamaan.", false, "Tidak boleh, itu yang mencegah data race.")
                fill("Fungsi yang mengubah String pinjaman:", "fn f(s: ___) { s.push('x'); }", listOf("String", "&String", "&mut String", "*String"), 2, "Butuh mutable reference.")
                output("Apa output-nya?", """
                    let a = [10, 20, 30, 40];
                    let s = &a[1..3];
                    println!("{}", s.len());
                """, "2", why = "Indeks 1 dan 2 → 2 elemen.")
                mcq("Kenapa `v.push(4)` saat masih ada `&v[0]` ditolak?", listOf("Vec penuh", "push bisa merealokasi buffer sehingga referensi jadi dangling", "Rust tidak mendukung push", "Karena angka 4"), 1, "Realokasi memindahkan data ke alamat baru.")

                cyber {
                    blue("Iterator invalidation (bug yang sama di C++ `std::vector`) sudah menjadi sumber CVE. Borrow checker menolaknya saat compile.")
                    red("Ketika menganalisis binary Rust, nama simbol termangling `_ZN...` dan banyak bounds-check panic handler (`panic_bounds_check`) adalah ciri khasnya.")
                }
                source(Sources.RUST_BOOK)
            }

            lesson("rs-enums", "Struct, Enum & Error", "match, Option, Result, dan operator ?", 15) {
                h("Struct & impl")
                code("rust", """
                    struct Pemain { nama: String, xp: u32 }

                    impl Pemain {
                        fn naik(&mut self, jumlah: u32) { self.xp += jumlah; }
                    }
                """)
                h("Enum + match")
                code("rust", """
                    enum Paket { Tcp { port: u16 }, Udp { port: u16 }, Icmp }

                    fn jelaskan(p: &Paket) -> String {
                        match p {
                            Paket::Tcp { port: 22 } => "SSH".into(),
                            Paket::Tcp { port } => format!("TCP {port}"),
                            Paket::Udp { port } => format!("UDP {port}"),
                            Paket::Icmp => "ping".into(),
                        }
                    }
                """)
                p("`match` wajib **exhaustive**: semua kemungkinan harus ditangani, compiler akan protes jika ada yang terlewat.")
                h("Tidak ada null: Option")
                code("rust", """
                    fn cari(id: u32) -> Option<&'static str> {
                        if id == 1 { Some("admin") } else { None }
                    }
                    if let Some(user) = cari(1) { println!("{user}"); }
                """)
                h("Error sebagai nilai: Result")
                code("rust", """
                    use std::fs;
                    use std::io;

                    fn baca_config() -> Result<String, io::Error> {
                        let isi = fs::read_to_string("config.toml")?;  // ? = kembalikan error jika gagal
                        Ok(isi.trim().to_string())
                    }
                """)
                warn("`.unwrap()` akan panic jika gagal. Bagus untuk prototipe, hindari di kode produksi yang memproses input tak tepercaya.")
                video("BpPEoZW5IiY", "Learn Rust Programming - Complete Course", "freeCodeCamp.org")

                mcq("Apa pengganti null di Rust?", listOf("nil", "Option<T>", "Result<T>", "void"), 1, "`Option` = Some(T) atau None.")
                tf("match di Rust harus menangani semua kemungkinan.", true, "Exhaustiveness checking.")
                fill("Propagasi error secara ringkas:", "let isi = fs::read_to_string(path)___;", listOf("!", "?", ".try", "??"), 1, "Operator `?`.")
                mcq("`.unwrap()` pada `None` akan...", listOf("Mengembalikan 0", "Panic", "Mengembalikan null", "Diabaikan"), 1, "unwrap panic jika None/Err.")
                arrange("Susun fungsi yang menangani Option:", "match cari(id) {", "    Some(u) => println!(\"{u}\"),", "    None => println!(\"tidak ada\"),", "}", why = "match dengan dua arm lalu tutup.")

                cyber {
                    blue("Parsing input jaringan dengan enum + match yang exhaustive membuat parser lebih tahan input berbahaya. Proyek seperti rustls (TLS) memakai pendekatan ini.")
                    blue("Panic karena `unwrap` pada input tak tepercaya adalah bug Denial of Service. Fuzzing dengan `cargo fuzz` membantu menemukannya.")
                    red("Saat fuzzing target Rust di lab, panic adalah crash yang menarik: biasanya DoS, kadang menunjukkan logika `unsafe` yang salah.")
                }
                source(Sources.RUST_BOOK); source(Sources.RUST_BY_EXAMPLE)
            }
        }
    ),
)
