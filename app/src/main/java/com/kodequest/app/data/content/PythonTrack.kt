package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

val PythonTrack = Track(
    id = TrackId.PYTHON,
    title = "Python",
    tagline = "Pisau Swiss para hacker",
    description = "Python mudah dibaca, punya pustaka melimpah, dan menjadi bahasa utama untuk otomasi keamanan: dari parsing log SOC, analisis malware, sampai menulis exploit proof-of-concept.",
    icon = "Py",
    sources = listOf(Sources.PY_TUTORIAL, Sources.THINK_PYTHON, Sources.OWASP, Sources.MITRE_ATTACK),
    modules = listOf(
        module("Dasar Python") {
            lesson("py-hello", "Halo, Python!", "Interpreter, print, dan variabel", 8) {
                h("Bahasa yang ramah pemula")
                p("Python dibuat Guido van Rossum (1991) dengan filosofi **keterbacaan**. Kode dijalankan oleh **interpreter** baris demi baris, jadi kamu bisa bereksperimen langsung di REPL.")
                code("python", """
                    print("Halo, dunia!")
                    nama = "Ada"
                    umur = 36
                    print(f"{nama} berumur {umur} tahun")
                """)
                bullets(
                    "Tidak perlu titik koma atau deklarasi tipe.",
                    "Indentasi (spasi) **wajib** dan menentukan blok kode.",
                    "Komentar diawali `#`.",
                )
                h("Tipe dinamis")
                p("Variabel di Python hanyalah **nama** yang menempel pada objek. Satu nama bisa menunjuk objek bertipe berbeda kapan saja.")
                code("python", """
                    x = 10        # int
                    x = "sepuluh" # sekarang str
                    print(type(x))   # <class 'str'>
                """)
                tip("Ketik `python3` di terminal untuk membuka REPL, lalu coba `import this` untuk membaca *The Zen of Python*.")
                video("x7X9w_GIm1s", "Python in 100 Seconds", "Fireship")
                video("rfscVS0vtbw", "Learn Python - Full Course for Beginners", "freeCodeCamp.org")

                mcq("Apa yang menentukan blok kode di Python?", listOf("Kurung kurawal", "Indentasi", "Titik koma", "Kata kunci end"), 1, "Python memakai indentasi.")
                output("Apa output-nya?", """
                    a = 3
                    b = 4
                    print(a * b)
                """, "12", why = "3 × 4 = 12.")
                output("Apa output-nya?", """
                    nama = "Rust"
                    print(f"Halo {nama}!")
                """, "Halo Rust!", why = "f-string mengganti {nama} dengan nilainya.")
                tf("Python wajib mendeklarasikan tipe variabel.", false, "Python bertipe dinamis.")
                fill("Cetak tipe variabel:", "x = 3.14\nprint(___(x))", listOf("typeof", "type", "class", "kind"), 1, "`type(x)` mengembalikan kelasnya.")

                cyber {
                    blue("Analis SOC memakai Python untuk mengotomasi triase: menarik alert dari SIEM, memperkaya IOC lewat API threat intel, dan membuat laporan.")
                    red("Banyak tools pentest open source ditulis dalam Python, misalnya Impacket, sqlmap, dan pwntools. Membaca kode sumbernya adalah cara belajar yang bagus.")
                }
                source(Sources.PY_TUTORIAL)
            }

            lesson("py-types", "Tipe Data & Operator", "int, float, str, bool, dan slicing", 10) {
                h("Tipe dasar")
                code("python", """
                    angka = 42            # int (presisi tak terbatas!)
                    desimal = 3.5         # float
                    teks = "hacker"       # str
                    aktif = True          # bool
                    kosong = None         # NoneType
                """)
                h("Operator")
                bullets("`//` pembagian bulat, `%` sisa bagi, `**` pangkat", "`==` sama dengan, `!=` tidak sama", "`and`, `or`, `not` untuk logika", "`in` untuk keanggotaan")
                code("python", """
                    print(7 / 2)    # 3.5
                    print(7 // 2)   # 3
                    print(7 % 2)    # 1
                    print(2 ** 10)  # 1024
                """)
                h("String & slicing")
                code("python", """
                    s = "reverse"
                    print(s[0])      # r
                    print(s[-1])     # e
                    print(s[0:3])    # rev
                    print(s[::-1])   # esrever
                    print(s.upper(), len(s))
                """)
                info("String di Python **immutable**: `s[0] = 'R'` akan error. Buat string baru sebagai gantinya.")
                h("bytes vs str")
                p("Dalam keamanan kamu sering bekerja dengan **bytes** (data mentah) bukan teks: `b\"\\x90\\x90\"`. Konversi dengan `.encode()` dan `.decode()`.")
                code("python", """
                    data = "ABC".encode()      # b'ABC'
                    print(data.hex())          # 414243
                    print(bytes.fromhex("48 69").decode())  # Hi
                """)
                visual(VisualKind.BINARY)

                output("Apa output-nya?", "print(17 // 5, 17 % 5)", "3 2", why = "17 = 3×5 + 2.")
                output("Apa output-nya?", "print(\"python\"[::-1])", "nohtyp", why = "Slicing dengan langkah -1 membalik string.")
                mcq("Hasil `2 ** 3`?", listOf("6", "8", "9", "5"), 1, "Pangkat: 2³ = 8.")
                tf("String Python bisa diubah per karakter (mutable).", false, "String immutable.")
                fill("Ubah string ke bytes:", "b = \"flag\".___()", listOf("decode", "encode", "bytes", "hex"), 1, "`str.encode()` menghasilkan bytes.")
                output("Apa output-nya?", "print(\"ABC\".encode().hex())", "414243", why = "A=0x41, B=0x42, C=0x43.")

                cyber {
                    blue("Decoding cepat sangat berguna saat analisis: base64 di PowerShell berbahaya (`powershell -enc ...`) bisa dibongkar dengan `base64.b64decode(x).decode('utf-16le')`.")
                    red("Payload exploit ditulis sebagai bytes, misalnya `b\"A\" * 64 + alamat`. Modul `struct.pack('<Q', addr)` mengubah alamat ke little-endian.")
                }
                source(Sources.PY_TUTORIAL)
            }

            lesson("py-control", "Alur Kontrol", "if/elif, for, while, range", 10) {
                h("Percabangan")
                code("python", """
                    skor = 78
                    if skor >= 90:
                        grade = "A"
                    elif skor >= 75:
                        grade = "B"
                    else:
                        grade = "C"
                    print(grade)   # B
                """)
                h("for & range")
                code("python", """
                    for i in range(3):         # 0, 1, 2
                        print(i)

                    for i in range(10, 0, -3): # 10, 7, 4, 1
                        print(i)

                    for idx, huruf in enumerate("abc"):
                        print(idx, huruf)
                """)
                h("while, break, continue")
                code("python", """
                    tebakan = 0
                    while True:
                        tebakan += 1
                        if tebakan % 2 == 0:
                            continue
                        if tebakan > 5:
                            break
                        print(tebakan)   # 1 3 5
                """)
                tip("`for ... else` dijalankan jika loop selesai **tanpa** `break`, berguna untuk pencarian.")

                output("Apa output-nya? (pisahkan dengan spasi)", """
                    for i in range(1, 10, 4):
                        print(i, end=" ")
                """, "1 5 9", "1 5 9 ", why = "Mulai 1, langkah 4: 1, 5, 9.")
                mcq("Berapa kali `range(5)` berulang?", listOf("4", "5", "6", "Tak terbatas"), 1, "0 sampai 4.")
                tf("`elif` adalah singkatan dari else if.", true, "Benar.")
                fill("Hentikan loop:", "while True:\n    if selesai:\n        ___", listOf("stop", "exit", "break", "return 0"), 2, "`break` keluar dari loop.")
                arrange("Cetak bilangan genap 0..8:", "for i in range(10):", "    if i % 2 == 0:", "        print(i)", why = "Loop, cek genap, cetak.")

                cyber {
                    blue("Loop + kondisi adalah dasar deteksi brute force: hitung login gagal per IP dalam jendela waktu, lalu beri peringatan jika melewati ambang.")
                    red("Fuzzer sederhana pada dasarnya adalah loop yang mengirim input bervariasi dan mencatat crash. Lakukan hanya pada program milikmu atau target yang diizinkan.")
                }
                source(Sources.PY_TUTORIAL)
            }
        },

        module("Struktur Data & Otomasi") {
            lesson("py-collections", "List, Dict, Set, Tuple", "Koleksi dan referensi objek", 14) {
                h("Empat koleksi utama")
                code("python", """
                    port = [22, 80, 443]           # list: berurutan, bisa diubah
                    koordinat = (6.2, 106.8)       # tuple: tidak bisa diubah
                    layanan = {22: "ssh", 80: "http"}  # dict: key -> value
                    unik = {"a", "b", "a"}          # set: {'a', 'b'}
                """)
                bullets(
                    "`list.append(x)`, `list.pop()`, `sorted(list)`",
                    "`dict.get(k, default)`, `dict.items()`",
                    "`set` cocok untuk menghapus duplikat dan cek keanggotaan cepat",
                )
                h("Nama vs objek (aliasing)")
                p("Assignment `b = a` **tidak menyalin** list; kedua nama menunjuk objek yang sama. Ubah lewat `b`, maka `a` ikut berubah.")
                visual(VisualKind.PY_REFERENCES)
                code("python", """
                    a = [1, 2, 3]
                    b = a
                    b.append(4)
                    print(a)          # [1, 2, 3, 4]  (!)
                    c = a.copy()      # salinan dangkal
                    print(a is c)     # False
                """)
                h("Comprehension")
                code("python", """
                    kuadrat = [x * x for x in range(5)]          # [0, 1, 4, 9, 16]
                    genap = {x for x in range(10) if x % 2 == 0}
                    peta = {p: "terbuka" for p in [22, 80]}
                """)

                output("Apa output-nya?", """
                    a = [1, 2]
                    b = a
                    b.append(3)
                    print(len(a))
                """, "3", why = "a dan b adalah objek yang sama.")
                output("Apa output-nya?", "print(len({1, 2, 2, 3, 3, 3}))", "3", why = "Set menyimpan elemen unik: {1, 2, 3}.")
                mcq("Koleksi mana yang tidak bisa diubah?", listOf("list", "dict", "tuple", "set"), 2, "Tuple immutable.")
                fill("Ambil value dengan default:", "layanan = {22: \"ssh\"}\nprint(layanan.___(8080, \"?\"))", listOf("find", "get", "pop", "at"), 1, "`dict.get(key, default)`.")
                output("Apa output-nya?", "print([x * 2 for x in range(3)])", "[0, 2, 4]", why = "Comprehension mengalikan 0, 1, 2 dengan 2.")
                tf("`b = a.copy()` membuat objek list baru.", true, "copy() membuat salinan dangkal.")

                cyber {
                    blue("Dict & Counter (`collections.Counter`) cocok untuk menghitung frekuensi IP di log akses dan menemukan anomali.")
                    blue("Set dipakai untuk membandingkan IOC: `iocs & koneksi_aktif` langsung memberi IP berbahaya yang sedang terhubung.")
                    red("Wordlist untuk password audit (yang diizinkan) sering dibangun dengan comprehension: kombinasi nama + tahun + simbol.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.THINK_PYTHON)
            }

            lesson("py-functions", "Fungsi & Exception", "def, argumen, lambda, try/except", 12) {
                h("Fungsi")
                code("python", """
                    def sapa(nama, salam="Halo"):
                        return f"{salam}, {nama}!"

                    print(sapa("Linus"))               # Halo, Linus!
                    print(sapa("Grace", salam="Hai"))  # argumen bernama
                """)
                code("python", """
                    def total(*angka, **opsi):
                        hasil = sum(angka)
                        return round(hasil, opsi.get("digit", 0))

                    kuadrat = lambda x: x * x
                """)
                warn("Jangan pakai list/dict sebagai nilai default (`def f(x=[])`); objek itu dibagi antar pemanggilan!")
                h("Exception")
                code("python", """
                    try:
                        port = int(input("Port: "))
                    except ValueError:
                        print("Harus angka!")
                    else:
                        print("OK", port)
                    finally:
                        print("selesai")
                """)
                h("File dengan context manager")
                code("python", """
                    with open("auth.log", encoding="utf-8") as f:
                        for baris in f:
                            if "Failed password" in baris:
                                print(baris.strip())
                """)
                tip("`with` otomatis menutup file meski terjadi exception.")

                output("Apa output-nya?", """
                    def f(x, y=2):
                        return x ** y
                    print(f(3))
                """, "9", why = "y default 2, jadi 3² = 9.")
                output("Apa output-nya?", """
                    try:
                        int("abc")
                    except ValueError:
                        print("salah")
                """, "salah", why = "int('abc') memunculkan ValueError.")
                mcq("Blok yang selalu dijalankan?", listOf("try", "except", "else", "finally"), 3, "`finally` selalu jalan.")
                fill("Buka file yang otomatis ditutup:", "___ open(\"a.txt\") as f:\n    data = f.read()", listOf("using", "with", "try", "open"), 1, "Context manager `with`.")
                tf("Lambda bisa berisi banyak pernyataan.", false, "Lambda hanya satu ekspresi.")

                cyber {
                    blue("Skrip deteksi brute force SSH: baca `/var/log/auth.log`, ekstrak IP dari baris \"Failed password\" dengan regex, hitung dengan Counter, laporkan IP yang melebihi ambang.")
                    red("Penanganan exception yang buruk bisa membocorkan informasi (stack trace berisi path & versi). Di web app, ini termasuk *Security Misconfiguration* di OWASP Top 10.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.OWASP)
            }

            lesson("py-security", "Python untuk Keamanan", "hashlib, socket, regex, subprocess", 15) {
                h("Hash untuk integritas")
                code("python", """
                    import hashlib

                    def sha256_file(path):
                        h = hashlib.sha256()
                        with open(path, "rb") as f:
                            for blok in iter(lambda: f.read(8192), b""):
                                h.update(blok)
                        return h.hexdigest()
                """)
                p("Hash dipakai untuk memastikan file tidak berubah dan untuk mencari sampel malware di database seperti VirusTotal atau MalwareBazaar.")
                h("Regex untuk parsing log")
                code("python", """
                    import re
                    from collections import Counter

                    pola = re.compile(r"Failed password .* from (\d+\.\d+\.\d+\.\d+)")
                    hitung = Counter()
                    with open("auth.log") as f:
                        for baris in f:
                            m = pola.search(baris)
                            if m:
                                hitung[m.group(1)] += 1
                    print(hitung.most_common(5))
                """)
                h("Socket: cek port milikmu sendiri")
                code("python", """
                    import socket

                    def port_terbuka(host, port, timeout=0.5):
                        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                            s.settimeout(timeout)
                            return s.connect_ex((host, port)) == 0

                    for p in [22, 80, 443]:
                        print(p, port_terbuka("127.0.0.1", p))
                """)
                warn("Memindai jaringan/server tanpa izin pemiliknya bisa melanggar hukum (di Indonesia, UU ITE pasal akses ilegal). Latih di localhost, VM milikmu, atau platform seperti TryHackMe/HackTheBox.")
                h("subprocess dengan aman")
                code("python", """
                    import subprocess
                    # AMAN: argumen berupa list, tanpa shell
                    subprocess.run(["ping", "-c", "1", host], check=True)
                    # BAHAYA: shell=True + input user = command injection
                    # subprocess.run(f"ping -c 1 {host}", shell=True)
                """)

                mcq("Modul untuk menghitung SHA-256?", listOf("crypto", "hashlib", "secrets", "random"), 1, "`hashlib.sha256()`.")
                tf("`subprocess.run(cmd, shell=True)` dengan input user berisiko command injection.", true, "Input seperti `; rm -rf ~` akan dieksekusi shell.")
                mcq("Nilai `connect_ex` jika koneksi berhasil?", listOf("1", "0", "True", "-1"), 1, "connect_ex mengembalikan 0 jika sukses.")
                fill("Hitung frekuensi IP:", "from collections import ___\nc = ___(ips)", listOf("Counter", "Count", "dict", "Tally"), 0, "`collections.Counter`.")
                mcq("Untuk token rahasia yang aman, gunakan modul...", listOf("random", "secrets", "time", "uuid1"), 1, "`secrets` memakai CSPRNG; `random` dapat diprediksi.")

                cyber(lab = "Coba tulis skrip pendeteksi brute force di laptopmu memakai file log contoh.") {
                    blue("File Integrity Monitoring sederhana: simpan hash SHA-256 file penting, jalankan berkala, beri alert jika berubah (prinsip yang sama dengan AIDE/Tripwire).")
                    blue("Pemetaan ke MITRE ATT&CK: brute force = T1110, command injection biasanya berujung ke T1059 (Command and Scripting Interpreter).")
                    red("Port scanner sederhana di atas adalah versi mini Nmap (T1046 Network Service Discovery). Pakai hanya pada aset yang kamu miliki atau dalam scope engagement resmi.")
                    red("pwntools (Python) adalah framework standar CTF untuk berinteraksi dengan binary/servis, menyusun payload, dan memakai ROP.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.OWASP); source(Sources.MITRE_ATTACK)
            }
        }
    ),
)
