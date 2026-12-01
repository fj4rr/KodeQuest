package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

/** English version of [PythonTrack]. Lesson IDs must match so progress carries over. */
val PythonTrackEn = Track(
    id = TrackId.PYTHON,
    title = "Python",
    tagline = "The hacker's Swiss army knife",
    description = "Python is easy to read, has libraries for everything, and is the go-to language for security automation: parsing SOC logs, analyzing malware, even writing proof-of-concept exploits.",
    icon = "Py",
    sources = listOf(Sources.PY_TUTORIAL, Sources.THINK_PYTHON, Sources.OWASP, Sources.MITRE_ATTACK),
    modules = listOf(
        module("Python Basics") {
            lesson("py-hello", "Hello, Python!", "The interpreter, print, and variables", 8) {
                h("A beginner-friendly language")
                p("Guido van Rossum created Python (1991) with **readability** as the big idea. Code is run by an **interpreter** line by line, so you can mess around directly in the REPL.")
                code("python", """
                    print("Hello, world!")
                    name = "Ada"
                    age = 36
                    print(f"{name} is {age} years old")
                """)
                bullets(
                    "No semicolons or type declarations needed.",
                    "Indentation (spaces) is **required** and defines code blocks.",
                    "Comments start with `#`.",
                )
                h("Dynamic typing")
                p("A Python variable is just a **name** stuck onto an object. The same name can point to objects of different types whenever you want.")
                code("python", """
                    x = 10        # int
                    x = "ten"     # now a str
                    print(type(x))   # <class 'str'>
                """)
                tip("Type `python3` in a terminal to open the REPL, then try `import this` to read *The Zen of Python*.")
                video("x7X9w_GIm1s", "Python in 100 Seconds", "Fireship")
                video("rfscVS0vtbw", "Learn Python - Full Course for Beginners", "freeCodeCamp.org")

                mcq("What defines a code block in Python?", listOf("Curly braces", "Indentation", "Semicolons", "The end keyword"), 1, "Python uses indentation.")
                output("What does it print?", """
                    a = 3
                    b = 4
                    print(a * b)
                """, "12", why = "3 × 4 = 12.")
                output("What does it print?", """
                    name = "Rust"
                    print(f"Hello {name}!")
                """, "Hello Rust!", why = "The f-string swaps {name} for its value.")
                tf("Python requires you to declare variable types.", false, "Python is dynamically typed.")
                fill("Print a variable's type:", "x = 3.14\nprint(___(x))", listOf("typeof", "type", "class", "kind"), 1, "`type(x)` returns its class.")

                cyber {
                    blue("SOC analysts use Python to automate triage: pulling alerts from the SIEM, enriching IOCs via threat intel APIs, and writing reports.")
                    red("Lots of open source pentest tools are written in Python, like Impacket, sqlmap, and pwntools. Reading their source is a great way to learn.")
                }
                source(Sources.PY_TUTORIAL)
            }

            lesson("py-types", "Data Types & Operators", "int, float, str, bool, and slicing", 10) {
                h("Basic types")
                code("python", """
                    number = 42            # int (unlimited precision!)
                    decimal = 3.5          # float
                    text = "hacker"        # str
                    active = True          # bool
                    nothing = None         # NoneType
                """)
                h("Operators")
                bullets("`//` floor division, `%` remainder, `**` power", "`==` equal, `!=` not equal", "`and`, `or`, `not` for logic", "`in` for membership")
                code("python", """
                    print(7 / 2)    # 3.5
                    print(7 // 2)   # 3
                    print(7 % 2)    # 1
                    print(2 ** 10)  # 1024
                """)
                h("Strings & slicing")
                code("python", """
                    s = "reverse"
                    print(s[0])      # r
                    print(s[-1])     # e
                    print(s[0:3])    # rev
                    print(s[::-1])   # esrever
                    print(s.upper(), len(s))
                """)
                info("Python strings are **immutable**: `s[0] = 'R'` throws an error. Make a new string instead.")
                h("bytes vs str")
                p("In security you often deal with **bytes** (raw data) instead of text: `b\"\\x90\\x90\"`. Convert with `.encode()` and `.decode()`.")
                code("python", """
                    data = "ABC".encode()      # b'ABC'
                    print(data.hex())          # 414243
                    print(bytes.fromhex("48 69").decode())  # Hi
                """)
                visual(VisualKind.BINARY)

                output("What does it print?", "print(17 // 5, 17 % 5)", "3 2", why = "17 = 3×5 + 2.")
                output("What does it print?", "print(\"python\"[::-1])", "nohtyp", why = "Slicing with step -1 reverses the string.")
                mcq("Result of `2 ** 3`?", listOf("6", "8", "9", "5"), 1, "Power: 2³ = 8.")
                tf("Python strings can be changed character by character (mutable).", false, "Strings are immutable.")
                fill("Turn a string into bytes:", "b = \"flag\".___()", listOf("decode", "encode", "bytes", "hex"), 1, "`str.encode()` gives you bytes.")
                output("What does it print?", "print(\"ABC\".encode().hex())", "414243", why = "A=0x41, B=0x42, C=0x43.")

                cyber {
                    blue("Quick decoding is super handy in analysis: sketchy base64 PowerShell (`powershell -enc ...`) can be unpacked with `base64.b64decode(x).decode('utf-16le')`.")
                    red("Exploit payloads are written as bytes, like `b\"A\" * 64 + address`. `struct.pack('<Q', addr)` turns an address into little-endian bytes.")
                }
                source(Sources.PY_TUTORIAL)
            }

            lesson("py-control", "Control Flow", "if/elif, for, while, range", 10) {
                h("Branching")
                code("python", """
                    score = 78
                    if score >= 90:
                        grade = "A"
                    elif score >= 75:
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

                    for idx, letter in enumerate("abc"):
                        print(idx, letter)
                """)
                h("while, break, continue")
                code("python", """
                    guess = 0
                    while True:
                        guess += 1
                        if guess % 2 == 0:
                            continue
                        if guess > 5:
                            break
                        print(guess)   # 1 3 5
                """)
                tip("`for ... else` runs when the loop finishes **without** a `break`, handy for searches.")

                output("What does it print? (separate with spaces)", """
                    for i in range(1, 10, 4):
                        print(i, end=" ")
                """, "1 5 9", "1 5 9 ", why = "Start at 1, step 4: 1, 5, 9.")
                mcq("How many times does `range(5)` loop?", listOf("4", "5", "6", "Forever"), 1, "0 through 4.")
                tf("`elif` is short for else if.", true, "Yep.")
                fill("Stop the loop:", "while True:\n    if done:\n        ___", listOf("stop", "exit", "break", "return 0"), 2, "`break` exits the loop.")
                arrange("Print the even numbers 0..8:", "for i in range(10):", "    if i % 2 == 0:", "        print(i)", why = "Loop, check if even, print.")

                cyber {
                    blue("Loops + conditions are the core of brute force detection: count failed logins per IP in a time window, then alert when it crosses a threshold.")
                    red("A simple fuzzer is basically a loop that throws varied input at a program and logs crashes. Only do it on your own programs or allowed targets.")
                }
                source(Sources.PY_TUTORIAL)
            }
        },

        module("Data Structures & Automation") {
            lesson("py-collections", "List, Dict, Set, Tuple", "Collections and object references", 14) {
                h("The four main collections")
                code("python", """
                    ports = [22, 80, 443]           # list: ordered, changeable
                    coords = (6.2, 106.8)           # tuple: can't be changed
                    services = {22: "ssh", 80: "http"}  # dict: key -> value
                    unique = {"a", "b", "a"}        # set: {'a', 'b'}
                """)
                bullets(
                    "`list.append(x)`, `list.pop()`, `sorted(list)`",
                    "`dict.get(k, default)`, `dict.items()`",
                    "`set` is great for removing duplicates and fast membership checks",
                )
                h("Names vs objects (aliasing)")
                p("Assignment `b = a` **does not copy** the list; both names point to the same object. Change it through `b` and `a` changes too.")
                visual(VisualKind.PY_REFERENCES)
                code("python", """
                    a = [1, 2, 3]
                    b = a
                    b.append(4)
                    print(a)          # [1, 2, 3, 4]  (!)
                    c = a.copy()      # shallow copy
                    print(a is c)     # False
                """)
                h("Comprehensions")
                code("python", """
                    squares = [x * x for x in range(5)]          # [0, 1, 4, 9, 16]
                    evens = {x for x in range(10) if x % 2 == 0}
                    status = {p: "open" for p in [22, 80]}
                """)

                output("What does it print?", """
                    a = [1, 2]
                    b = a
                    b.append(3)
                    print(len(a))
                """, "3", why = "a and b are the same object.")
                output("What does it print?", "print(len({1, 2, 2, 3, 3, 3}))", "3", why = "A set keeps unique items: {1, 2, 3}.")
                mcq("Which collection can't be changed?", listOf("list", "dict", "tuple", "set"), 2, "Tuples are immutable.")
                fill("Get a value with a default:", "services = {22: \"ssh\"}\nprint(services.___(8080, \"?\"))", listOf("find", "get", "pop", "at"), 1, "`dict.get(key, default)`.")
                output("What does it print?", "print([x * 2 for x in range(3)])", "[0, 2, 4]", why = "The comprehension doubles 0, 1, 2.")
                tf("`b = a.copy()` creates a new list object.", true, "copy() makes a shallow copy.")

                cyber {
                    blue("Dicts & Counter (`collections.Counter`) are perfect for counting IP frequency in access logs and spotting anomalies.")
                    blue("Sets make IOC matching easy: `iocs & active_connections` instantly gives you the bad IPs currently connected.")
                    red("Wordlists for (authorized) password audits are often built with comprehensions: names + years + symbols.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.THINK_PYTHON)
            }

            lesson("py-functions", "Functions & Exceptions", "def, arguments, lambda, try/except", 12) {
                h("Functions")
                code("python", """
                    def greet(name, greeting="Hello"):
                        return f"{greeting}, {name}!"

                    print(greet("Linus"))                  # Hello, Linus!
                    print(greet("Grace", greeting="Hi"))   # keyword argument
                """)
                code("python", """
                    def total(*numbers, **options):
                        result = sum(numbers)
                        return round(result, options.get("digits", 0))

                    square = lambda x: x * x
                """)
                warn("Don't use a list/dict as a default value (`def f(x=[])`); that same object gets shared between calls!")
                h("Exceptions")
                code("python", """
                    try:
                        port = int(input("Port: "))
                    except ValueError:
                        print("Has to be a number!")
                    else:
                        print("OK", port)
                    finally:
                        print("done")
                """)
                h("Files with a context manager")
                code("python", """
                    with open("auth.log", encoding="utf-8") as f:
                        for line in f:
                            if "Failed password" in line:
                                print(line.strip())
                """)
                tip("`with` closes the file automatically, even if an exception happens.")

                output("What does it print?", """
                    def f(x, y=2):
                        return x ** y
                    print(f(3))
                """, "9", why = "y defaults to 2, so 3² = 9.")
                output("What does it print?", """
                    try:
                        int("abc")
                    except ValueError:
                        print("wrong")
                """, "wrong", why = "int('abc') raises a ValueError.")
                mcq("Which block always runs?", listOf("try", "except", "else", "finally"), 3, "`finally` always runs.")
                fill("Open a file that closes itself:", "___ open(\"a.txt\") as f:\n    data = f.read()", listOf("using", "with", "try", "open"), 1, "The `with` context manager.")
                tf("A lambda can contain multiple statements.", false, "A lambda is just one expression.")

                cyber {
                    blue("SSH brute force detector: read `/var/log/auth.log`, pull IPs out of \"Failed password\" lines with a regex, count them with Counter, report IPs over the threshold.")
                    red("Sloppy exception handling can leak info (stack traces with paths & versions). In web apps that's *Security Misconfiguration* in the OWASP Top 10.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.OWASP)
            }

            lesson("py-security", "Python for Security", "hashlib, socket, regex, subprocess", 15) {
                h("Hashes for integrity")
                code("python", """
                    import hashlib

                    def sha256_file(path):
                        h = hashlib.sha256()
                        with open(path, "rb") as f:
                            for chunk in iter(lambda: f.read(8192), b""):
                                h.update(chunk)
                        return h.hexdigest()
                """)
                p("Hashes make sure a file hasn't changed, and let you look up malware samples in databases like VirusTotal or MalwareBazaar.")
                h("Regex for log parsing")
                code("python", """
                    import re
                    from collections import Counter

                    pattern = re.compile(r"Failed password .* from (\d+\.\d+\.\d+\.\d+)")
                    counts = Counter()
                    with open("auth.log") as f:
                        for line in f:
                            m = pattern.search(line)
                            if m:
                                counts[m.group(1)] += 1
                    print(counts.most_common(5))
                """)
                h("Sockets: check your own ports")
                code("python", """
                    import socket

                    def port_open(host, port, timeout=0.5):
                        with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
                            s.settimeout(timeout)
                            return s.connect_ex((host, port)) == 0

                    for p in [22, 80, 443]:
                        print(p, port_open("127.0.0.1", p))
                """)
                warn("Scanning networks/servers without the owner's permission can be illegal pretty much everywhere. Practice on localhost, your own VMs, or platforms like TryHackMe/HackTheBox.")
                h("subprocess, the safe way")
                code("python", """
                    import subprocess
                    # SAFE: args as a list, no shell
                    subprocess.run(["ping", "-c", "1", host], check=True)
                    # DANGER: shell=True + user input = command injection
                    # subprocess.run(f"ping -c 1 {host}", shell=True)
                """)

                mcq("Which module computes SHA-256?", listOf("crypto", "hashlib", "secrets", "random"), 1, "`hashlib.sha256()`.")
                tf("`subprocess.run(cmd, shell=True)` with user input risks command injection.", true, "Input like `; rm -rf ~` gets run by the shell.")
                mcq("What does `connect_ex` return when the connection works?", listOf("1", "0", "True", "-1"), 1, "connect_ex returns 0 on success.")
                fill("Count IP frequency:", "from collections import ___\nc = ___(ips)", listOf("Counter", "Count", "dict", "Tally"), 0, "`collections.Counter`.")
                mcq("For secure secret tokens, use the module...", listOf("random", "secrets", "time", "uuid1"), 1, "`secrets` uses a CSPRNG; `random` is predictable.")

                cyber(lab = "Try writing a brute force detector on your laptop using a sample log file.") {
                    blue("Simple File Integrity Monitoring: store SHA-256 hashes of important files, re-check periodically, alert if something changed (same idea as AIDE/Tripwire).")
                    blue("MITRE ATT&CK mapping: brute force = T1110, command injection usually leads to T1059 (Command and Scripting Interpreter).")
                    red("The tiny port scanner above is a mini Nmap (T1046 Network Service Discovery). Only use it on assets you own or within an official engagement scope.")
                    red("pwntools (Python) is the standard CTF framework for talking to binaries/services, building payloads, and doing ROP.")
                }
                source(Sources.PY_TUTORIAL); source(Sources.OWASP); source(Sources.MITRE_ATTACK)
            }
        }
    ),
)
