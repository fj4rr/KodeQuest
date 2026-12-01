package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

val CTrack = Track(
    id = TrackId.C,
    title = "Bahasa C",
    tagline = "Bahasa ibu sistem operasi",
    description = "C dipakai untuk kernel Linux, firmware, interpreter Python, sampai malware. Memahami C berarti memahami bagaimana memori benar-benar bekerja, fondasi wajib untuk exploit development dan reverse engineering.",
    icon = "C",
    sources = listOf(Sources.WIKIBOOKS_C, Sources.CPPREF_C, Sources.MODERN_C, Sources.CWE, Sources.OWASP),
    modules = listOf(
        module("Fondasi") {
            lesson("c-hello", "Halo, C!", "Struktur program, kompilasi, dan printf", 8) {
                h("Kenapa belajar C?")
                p("C diciptakan Dennis Ritchie di Bell Labs (1972) untuk menulis ulang sistem operasi UNIX. Sampai sekarang C masih menjadi bahasa untuk **kernel**, **driver**, **embedded**, dan runtime bahasa lain (CPython ditulis dalam C!).")
                p("C adalah bahasa **terkompilasi**: kode sumber `.c` diterjemahkan oleh compiler (misalnya `gcc` atau `clang`) menjadi kode mesin yang langsung dijalankan CPU.")
                h("Program pertama")
                code("c", """
                    #include <stdio.h>   // pustaka input/output standar

                    int main(void) {     // titik awal setiap program C
                        printf("Halo, dunia!\n");
                        return 0;        // 0 = sukses ke sistem operasi
                    }
                """, "hello.c")
                bullets(
                    "`#include` menyalin header sebelum kompilasi (tahap preprocessor).",
                    "`main` adalah fungsi yang dipanggil pertama kali.",
                    "`\\n` adalah karakter baris baru.",
                    "Setiap pernyataan diakhiri titik koma `;`.",
                )
                h("Kompilasi & jalankan")
                code("bash", """
                    gcc -Wall -Wextra -o hello hello.c
                    ./hello
                """)
                tip("Selalu pakai `-Wall -Wextra`. Peringatan compiler adalah teman terbaikmu untuk menemukan bug lebih awal.")
                info("Tahapan build: preprocessor → compiler (menghasilkan assembly) → assembler (object file .o) → linker (executable). Coba `gcc -S hello.c` untuk melihat assembly-nya!")
                video("U3aXWizDbQ4", "C in 100 Seconds", "Fireship")
                video("KJgsSFOSQv0", "C Programming Tutorial for Beginners", "freeCodeCamp.org")

                mcq("Fungsi apa yang pertama kali dijalankan pada program C?", listOf("start()", "main()", "init()", "printf()"), 1, "Runtime C memanggil `main` setelah inisialisasi.")
                tf("C adalah bahasa interpretasi seperti Python.", false, "C dikompilasi menjadi kode mesin sebelum dijalankan.")
                mcq("Apa arti `return 0;` di main?", listOf("Program error", "Program sukses", "Mengulang program", "Mencetak 0"), 1, "Kode keluar 0 berarti sukses bagi sistem operasi.")
                fill("Lengkapi agar printf bisa dipakai:", "#include <___>\nint main(void) { printf(\"hi\"); }", listOf("stdlib.h", "stdio.h", "string.h", "math.h"), 1, "`printf` dideklarasikan di `stdio.h`.")
                arrange("Susun program C yang valid:", "#include <stdio.h>", "int main(void) {", "    printf(\"Halo\\n\");", "    return 0;", "}", why = "Include dulu, lalu definisi main, isi, return, dan kurung penutup.")
                output("Apa output program ini?", """
                    #include <stdio.h>
                    int main(void) {
                        printf("%d", 7 + 3);
                        return 0;
                    }
                """, "10", why = "`%d` mencetak bilangan bulat; 7 + 3 = 10.")

                cyber {
                    blue("Banyak tools pertahanan (antivirus engine, IDS seperti Suricata, osquery) ditulis dalam C/C++. Memahami C membantu membaca kode sumber dan advisori keamanannya.")
                    blue("Flag hardening saat kompilasi: `-fstack-protector-strong`, `-D_FORTIFY_SOURCE=2`, `-fPIE -pie`, `-Wl,-z,relro,-z,now`. Ini standar di distro Linux modern.")
                    red("Di CTF, kamu sering diberi binary hasil kompilasi C. Tahu bagaimana C diterjemahkan ke assembly membuat analisis jauh lebih cepat.")
                    red("Opsi `gcc -S` dan situs seperti Compiler Explorer membantu melihat pola assembly dari kode C, latihan bagus sebelum masuk reverse engineering.")
                }
                source(Sources.WIKIBOOKS_C)
            }

            lesson("c-types", "Variabel & Tipe Data", "int, char, float, sizeof, dan overflow", 10) {
                h("Variabel adalah kotak di memori")
                p("Setiap variabel punya **tipe** yang menentukan ukuran (dalam byte) dan cara bit-nya ditafsirkan. Di C kamu wajib mendeklarasikan tipe sebelum memakai variabel.")
                code("c", """
                    int umur = 21;          // biasanya 4 byte
                    char huruf = 'A';       // 1 byte, sebenarnya angka 65
                    float pi = 3.14f;       // 4 byte, presisi tunggal
                    double e = 2.71828;     // 8 byte
                    unsigned int u = 4000000000u;

                    printf("%d %c %.2f %zu\n", umur, huruf, pi, sizeof(double));
                """)
                h("Format specifier penting")
                bullets("`%d` int bertanda", "`%u` unsigned", "`%c` karakter", "`%s` string", "`%f` float/double", "`%x` heksadesimal", "`%p` alamat pointer", "`%zu` hasil sizeof")
                h("Integer overflow")
                p("Tipe punya batas. `int` 32-bit hanya bisa sampai 2.147.483.647. Untuk **unsigned**, kelebihan nilai akan *wrap around* kembali ke 0. Untuk **signed**, overflow adalah *undefined behavior*: compiler boleh melakukan apa saja.")
                code("c", """
                    unsigned char x = 255;
                    x = x + 1;          // x sekarang 0 (wrap around)
                """)
                visual(VisualKind.BINARY)
                warn("Overflow integer sering menjadi akar bug keamanan, misalnya saat menghitung ukuran buffer: `malloc(n * sizeof(item))` dengan n besar bisa wrap ke angka kecil.")

                mcq("Berapa nilai `sizeof(char)` di C?", listOf("1", "2", "4", "Tergantung compiler"), 0, "Standar C menjamin sizeof(char) == 1.")
                mcq("Format specifier untuk mencetak heksadesimal?", listOf("%d", "%h", "%x", "%s"), 2, "`%x` mencetak dalam basis 16.")
                tf("Overflow pada signed int adalah undefined behavior di C.", true, "Hanya unsigned yang dijamin wrap around.")
                output("Apa output-nya?", """
                    unsigned char x = 250;
                    x += 10;
                    printf("%d", x);
                """, "4", why = "250 + 10 = 260, dan 260 mod 256 = 4.")
                output("Apa output-nya?", """
                    char c = 'A' + 2;
                    printf("%c", c);
                """, "C", why = "'A' adalah 65, ditambah 2 menjadi 67 yaitu 'C'.")
                fill("Cetak alamat variabel x:", "printf(\"___\", (void*)&x);", listOf("%d", "%s", "%p", "%c"), 2, "`%p` untuk pointer/alamat.")

                cyber {
                    blue("CWE-190 (Integer Overflow) masuk daftar CWE Top 25. Gunakan pemeriksaan seperti `__builtin_mul_overflow` atau validasi batas sebelum alokasi.")
                    red("Teknik klasik: memberi panjang negatif atau sangat besar agar perhitungan ukuran wrap, lalu alokasi menjadi kecil sementara penyalinan tetap besar, menghasilkan heap overflow. Pelajari di lab legal seperti pwn.college.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }

            lesson("c-control", "Percabangan & Perulangan", "if, switch, for, while", 10) {
                h("Percabangan")
                code("c", """
                    int skor = 85;
                    if (skor >= 90) {
                        printf("A\n");
                    } else if (skor >= 80) {
                        printf("B\n");
                    } else {
                        printf("C\n");
                    }
                """)
                p("Di C, kondisi bernilai **benar** jika bukan nol. Tidak ada tipe boolean bawaan sebelum C99 (`<stdbool.h>`).")
                h("Perulangan")
                code("c", """
                    for (int i = 0; i < 5; i++) {
                        printf("%d ", i);      // 0 1 2 3 4
                    }

                    int n = 3;
                    while (n > 0) {
                        printf("%d...", n--);
                    }
                """)
                h("switch")
                code("c", """
                    switch (opsi) {
                        case 1: puts("Mulai"); break;
                        case 2: puts("Keluar"); break;
                        default: puts("Tidak dikenal");
                    }
                """)
                warn("Lupa `break` di switch menyebabkan *fall-through*: eksekusi lanjut ke case berikutnya.")
                fun_("Bug `if (x = 5)` (assignment, bukan perbandingan) selalu benar. Pernah ada upaya backdoor kernel Linux tahun 2003 yang memakai trik ini: `if ((options == (__WCLONE|__WALL)) && (current->uid = 0))`.")

                mcq("Berapa kali loop ini berjalan? `for (int i = 0; i < 10; i += 3)`", listOf("3", "4", "10", "Tak terbatas"), 1, "i = 0, 3, 6, 9 → 4 kali.")
                output("Apa output-nya?", """
                    int x = 0;
                    if (x = 5) printf("ya");
                    else printf("tidak");
                """, "ya", why = "`x = 5` adalah assignment bernilai 5 (bukan nol), jadi benar.")
                tf("Tanpa `break`, case berikutnya di switch juga dieksekusi.", true, "Itu disebut fall-through.")
                fill("Cetak 1 sampai 5:", "for (int i = 1; i ___ 5; i++) printf(\"%d\", i);", listOf("<", "<=", ">", "=="), 1, "Butuh `<=` agar 5 ikut tercetak.")
                arrange("Susun hitung mundur 3..1:", "int n = 3;", "while (n > 0) {", "    printf(\"%d\\n\", n);", "    n--;", "}", why = "Inisialisasi, kondisi, cetak, lalu kurangi.")

                cyber {
                    blue("Kesalahan logika kondisi (misalnya `=` vs `==`) bisa membuka bypass otentikasi. Aktifkan `-Wall` (peringatan -Wparentheses) dan pakai static analyzer seperti `cppcheck` atau `clang --analyze`.")
                    red("Saat reverse engineering, pola `cmp` + `jXX` di assembly adalah if/loop. Membalik satu lompatan kondisi bisa mem-bypass cek lisensi, inti dari latihan crackme.")
                }
                source(Sources.WIKIBOOKS_C)
            }

            lesson("c-functions", "Fungsi & Scope", "Parameter, return, dan stack frame", 10) {
                h("Mendefinisikan fungsi")
                code("c", """
                    int tambah(int a, int b) {   // prototipe: tipe kembali, nama, parameter
                        return a + b;
                    }

                    int main(void) {
                        int hasil = tambah(2, 3);
                        printf("%d\n", hasil);   // 5
                    }
                """)
                p("C memakai **pass by value**: fungsi menerima *salinan* argumen. Mengubah parameter tidak mengubah variabel asal, kecuali kamu mengirim pointer.")
                h("Scope & lifetime")
                bullets(
                    "Variabel lokal hidup di **stack** dan hilang saat fungsi selesai.",
                    "Variabel global/`static` hidup sepanjang program.",
                    "Jangan pernah mengembalikan pointer ke variabel lokal!",
                )
                code("c", """
                    int *buruk(void) {
                        int x = 42;
                        return &x;   // BUG: x sudah tidak valid setelah return
                    }
                """)
                info("Setiap pemanggilan fungsi membuat **stack frame** berisi variabel lokal, saved base pointer, dan return address. Kamu akan melihatnya langsung di jalur Assembly.")
                visual(VisualKind.STACK_OVERFLOW)

                mcq("C mengirim argumen fungsi secara...", listOf("By reference", "By value", "By name", "Acak"), 1, "Selalu salinan; pointer pun disalin nilainya (alamatnya).")
                output("Apa output-nya?", """
                    void ubah(int x) { x = 99; }
                    int main(void) {
                        int a = 1;
                        ubah(a);
                        printf("%d", a);
                    }
                """, "1", why = "`ubah` hanya mengubah salinan.")
                tf("Variabel lokal disimpan di stack dan hilang saat fungsi return.", true, "Itulah sebabnya mengembalikan alamat variabel lokal berbahaya.")
                fill("Fungsi yang tidak mengembalikan nilai bertipe:", "___ sapa(void) { puts(\"hai\"); }", listOf("int", "void", "null", "empty"), 1, "`void` berarti tanpa nilai kembali.")
                mcq("Apa yang disimpan di stack frame?", listOf("Hanya kode program", "Variabel lokal & return address", "File yang dibuka", "Heap"), 1, "Frame berisi variabel lokal, saved rbp, dan return address.")

                cyber {
                    blue("Stack canary (`-fstack-protector`) menaruh nilai acak sebelum return address; jika berubah, program dihentikan sebelum `ret`.")
                    red("Return address di stack adalah target utama exploit stack buffer overflow: menimpanya berarti mengendalikan alur eksekusi (lihat lab Buffer Overflow).")
                }
                source(Sources.WIKIBOOKS_C)
            }
        },

        module("Memori & Keamanan") {
            lesson("c-arrays", "Array & String", "Null terminator dan off-by-one", 12) {
                h("Array")
                code("c", """
                    int nilai[5] = {90, 80, 70, 60, 50};
                    printf("%d\n", nilai[0]);    // 90
                    printf("%zu\n", sizeof(nilai) / sizeof(nilai[0]));  // 5
                """)
                p("Indeks dimulai dari **0**. C **tidak memeriksa batas array**: menulis `nilai[5]` akan menimpa memori lain tanpa error.")
                h("String = array char + '\\0'")
                code("c", """
                    char nama[6] = "Sinta";  // 5 huruf + '\0' = 6 byte
                    printf("%s punya %zu huruf\n", nama, strlen(nama));
                """)
                warn("Fungsi `gets()` dan `strcpy()` tanpa batas adalah sumber buffer overflow legendaris. Pakai `fgets()` dan `snprintf()`.")
                code("c", """
                    char buf[16];
                    fgets(buf, sizeof buf, stdin);      // aman: dibatasi ukuran buffer
                    buf[strcspn(buf, "\n")] = '\0';     // buang newline
                """)
                visual(VisualKind.STACK_OVERFLOW)

                mcq("Indeks terakhir dari `int a[10]`?", listOf("10", "9", "11", "0"), 1, "Indeks 0 sampai 9.")
                mcq("Berapa byte yang dibutuhkan string \"halo\"?", listOf("4", "5", "8", "3"), 1, "4 huruf + 1 null terminator.")
                tf("C otomatis menghentikan program jika menulis di luar batas array.", false, "Tidak ada bounds checking; itulah sumber buffer overflow.")
                fill("Baca input dengan aman:", "char buf[32];\n___(buf, sizeof buf, stdin);", listOf("gets", "fgets", "scanf", "strcpy"), 1, "`fgets` membatasi jumlah byte yang dibaca.")
                output("Apa output-nya?", """
                    char s[] = "rust";
                    printf("%zu", sizeof(s));
                """, "5", why = "sizeof menghitung termasuk '\\0', jadi 5.")

                cyber(lab = "Buka Lab \"Buffer Overflow & Canary\" untuk melihat input berlebih menimpa return address.") {
                    blue("CWE-787 (Out-of-bounds Write) adalah kelemahan #1 di CWE Top 25. Mitigasi: fungsi berbatas, AddressSanitizer (`-fsanitize=address`) saat testing, dan fuzzing (AFL++, libFuzzer).")
                    blue("Deteksi saat runtime: crash dengan pesan `*** stack smashing detected ***` berarti canary bekerja dan ada indikasi eksploitasi.")
                    red("Stack buffer overflow klasik: input lebih panjang dari buffer menimpa saved RBP lalu return address. Latih hanya di target legal: picoCTF, pwn.college, OverTheWire (Narnia/Protostar).")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE); source(Sources.OWASP)
            }

            lesson("c-pointers", "Pointer", "Alamat, dereference, dan aritmetika pointer", 15) {
                h("Apa itu pointer?")
                p("Pointer adalah variabel yang menyimpan **alamat memori** variabel lain. Operator `&` mengambil alamat, operator `*` mengambil nilai di alamat tersebut (*dereference*).")
                code("c", """
                    int a = 10;
                    int *p = &a;     // p menyimpan alamat a
                    *p = 42;         // ubah a lewat p
                    printf("%d\n", a);   // 42
                """)
                visual(VisualKind.POINTER)
                h("Pointer sebagai parameter")
                code("c", """
                    void tukar(int *x, int *y) {
                        int t = *x;
                        *x = *y;
                        *y = t;
                    }
                    // tukar(&a, &b);
                """)
                h("Aritmetika pointer")
                p("`p + 1` maju sebesar **ukuran tipe** yang ditunjuk, bukan 1 byte. Nama array juga meluruh (*decay*) menjadi pointer ke elemen pertama, jadi `arr[i]` sama dengan `*(arr + i)`.")
                warn("Pointer `NULL` atau pointer liar (*dangling*) yang di-dereference akan crash atau lebih buruk: membaca/menulis memori sembarangan.")
                video("XISnO2YhnsY", "Pointers - CS50 Shorts", "CS50")

                mcq("Operator untuk mengambil alamat variabel?", listOf("*", "&", "->", "#"), 1, "`&x` = alamat x.")
                output("Apa output-nya?", """
                    int a = 5;
                    int *p = &a;
                    *p = *p * 2;
                    printf("%d", a);
                """, "10", why = "p menunjuk ke a, jadi a dikali 2.")
                output("Apa output-nya?", """
                    int arr[] = {10, 20, 30};
                    int *p = arr;
                    printf("%d", *(p + 2));
                """, "30", why = "p + 2 menunjuk elemen ketiga.")
                tf("Jika p bertipe int* dan int 4 byte, maka p + 1 maju 4 byte.", true, "Aritmetika pointer berskala sesuai ukuran tipe.")
                fill("Tukar nilai lewat pointer:", "void tukar(int *x, int *y) {\n    int t = ___;\n    *x = *y;\n    *y = t;\n}", listOf("x", "&x", "*x", "**x"), 2, "Simpan nilai yang ditunjuk x, yaitu `*x`.")
                mcq("`arr[i]` setara dengan...", listOf("&arr + i", "*(arr + i)", "arr * i", "*arr + i"), 1, "Definisi indeks array di C.")

                cyber {
                    blue("Pointer bug (NULL dereference CWE-476, use-after-free CWE-416) mendominasi CVE di software C. Banyak organisasi kini mendorong bahasa memory-safe seperti Rust untuk kode baru.")
                    red("Arbitrary write primitive, yaitu kemampuan menulis nilai pilihan ke alamat pilihan, biasanya didapat dari pointer yang dikendalikan penyerang. Target klasik: GOT entry atau function pointer.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }

            lesson("c-memory", "Memori Dinamis", "malloc, free, dan bug heap", 12) {
                h("Stack vs Heap")
                bullets(
                    "**Stack**: otomatis, cepat, ukuran terbatas, hilang saat fungsi selesai.",
                    "**Heap**: manual lewat `malloc`/`free`, ukuran fleksibel, hidup sampai di-`free`.",
                )
                code("c", """
                    #include <stdlib.h>

                    int n = 10;
                    int *data = malloc(n * sizeof *data);
                    if (data == NULL) { perror("malloc"); return 1; }

                    for (int i = 0; i < n; i++) data[i] = i * i;

                    free(data);
                    data = NULL;   // cegah dangling pointer
                """)
                h("Bug heap yang terkenal")
                bullets(
                    "**Memory leak**: lupa `free`, memori terus bertambah.",
                    "**Use-after-free**: memakai pointer setelah di-`free`.",
                    "**Double free**: `free` dua kali pada pointer yang sama.",
                    "**Heap overflow**: menulis melewati blok yang dialokasikan.",
                )
                tip("Valgrind dan AddressSanitizer (`-fsanitize=address -g`) bisa mendeteksi semua bug di atas saat testing.")
                h("struct")
                code("c", """
                    typedef struct {
                        char nama[32];
                        int level;
                    } Pemain;

                    Pemain *p = malloc(sizeof *p);
                    p->level = 1;      // -> untuk akses lewat pointer
                """)

                mcq("Fungsi untuk melepas memori heap?", listOf("delete", "free", "release", "dispose"), 1, "`free(ptr)`.")
                tf("Memakai pointer setelah free disebut use-after-free.", true, "Ini salah satu bug paling sering dieksploitasi di browser.")
                mcq("Apa yang harus dicek setelah malloc?", listOf("Apakah hasilnya NULL", "Apakah hasilnya 0x1000", "Tidak perlu cek", "Ukuran stack"), 0, "malloc mengembalikan NULL jika gagal.")
                fill("Akses field lewat pointer struct:", "Pemain *p = ...;\np___level = 5;", listOf(".", "->", "::", "*"), 1, "`p->level` sama dengan `(*p).level`.")
                arrange("Urutan aman memakai heap:", "int *d = malloc(4 * sizeof *d);", "if (d == NULL) return 1;", "d[0] = 7;", "free(d);", "d = NULL;", why = "Alokasi, cek, pakai, bebaskan, lalu nolkan pointer.")

                cyber {
                    blue("Allocator modern (glibc tcache, Windows Segment Heap) punya integrity check untuk mendeteksi double free. Pakai juga hardened allocator seperti Scudo (default di Android) atau mimalloc secure mode.")
                    red("Use-after-free di browser sering dieksploitasi dengan *heap grooming*: mengisi ulang blok yang sudah di-free dengan data kendali penyerang. Pelajari konsepnya lewat how2heap (repo open source shellphish) di lingkungan lab.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }
        }
    ),
)
