package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

/** English version of [CTrack]. Lesson IDs must match so progress carries over. */
val CTrackEn = Track(
    id = TrackId.C,
    title = "C Language",
    tagline = "The mother tongue of operating systems",
    description = "C runs the Linux kernel, firmware, the Python interpreter, and yes, plenty of malware. Knowing C means knowing how memory really works, which is a must for exploit development and reverse engineering.",
    icon = "C",
    sources = listOf(Sources.WIKIBOOKS_C, Sources.CPPREF_C, Sources.MODERN_C, Sources.CWE, Sources.OWASP),
    modules = listOf(
        module("Foundations") {
            lesson("c-hello", "Hello, C!", "Program structure, compiling, and printf", 8) {
                h("Why learn C?")
                p("Dennis Ritchie created C at Bell Labs (1972) to rewrite the UNIX operating system. It's still the language of **kernels**, **drivers**, **embedded** devices, and other languages' runtimes (CPython is written in C!).")
                p("C is a **compiled** language: your `.c` source gets translated by a compiler (like `gcc` or `clang`) into machine code that the CPU runs directly.")
                h("Your first program")
                code("c", """
                    #include <stdio.h>   // standard input/output library

                    int main(void) {     // every C program starts here
                        printf("Hello, world!\n");
                        return 0;        // 0 = success, tells the OS all good
                    }
                """, "hello.c")
                bullets(
                    "`#include` pastes in a header before compiling (the preprocessor stage).",
                    "`main` is the first function that gets called.",
                    "`\\n` is the newline character.",
                    "Every statement ends with a semicolon `;`.",
                )
                h("Compile & run")
                code("bash", """
                    gcc -Wall -Wextra -o hello hello.c
                    ./hello
                """)
                tip("Always use `-Wall -Wextra`. Compiler warnings are your best friend for catching bugs early.")
                info("Build stages: preprocessor → compiler (outputs assembly) → assembler (.o object file) → linker (executable). Try `gcc -S hello.c` to see the assembly!")
                video("U3aXWizDbQ4", "C in 100 Seconds", "Fireship")
                video("KJgsSFOSQv0", "C Programming Tutorial for Beginners", "freeCodeCamp.org")

                mcq("Which function runs first in a C program?", listOf("start()", "main()", "init()", "printf()"), 1, "The C runtime calls `main` after setting things up.")
                tf("C is an interpreted language like Python.", false, "C gets compiled to machine code before it runs.")
                mcq("What does `return 0;` in main mean?", listOf("Program error", "Program succeeded", "Restart the program", "Print 0"), 1, "Exit code 0 means success to the OS.")
                fill("Fill in so printf works:", "#include <___>\nint main(void) { printf(\"hi\"); }", listOf("stdlib.h", "stdio.h", "string.h", "math.h"), 1, "`printf` is declared in `stdio.h`.")
                arrange("Build a valid C program:", "#include <stdio.h>", "int main(void) {", "    printf(\"Hello\\n\");", "    return 0;", "}", why = "Include first, then main, the body, return, and the closing brace.")
                output("What does this print?", """
                    #include <stdio.h>
                    int main(void) {
                        printf("%d", 7 + 3);
                        return 0;
                    }
                """, "10", why = "`%d` prints an integer; 7 + 3 = 10.")

                cyber {
                    blue("Tons of defensive tools (antivirus engines, IDS like Suricata, osquery) are written in C/C++. Knowing C helps you read their source and security advisories.")
                    blue("Hardening flags at compile time: `-fstack-protector-strong`, `-D_FORTIFY_SOURCE=2`, `-fPIE -pie`, `-Wl,-z,relro,-z,now`. These are standard on modern Linux distros.")
                    red("In CTFs you often get a compiled C binary. Knowing how C turns into assembly makes analysis way faster.")
                    red("`gcc -S` and sites like Compiler Explorer show you the assembly patterns behind C code, great practice before diving into reverse engineering.")
                }
                source(Sources.WIKIBOOKS_C)
            }

            lesson("c-types", "Variables & Data Types", "int, char, float, sizeof, and overflow", 10) {
                h("Variables are boxes in memory")
                p("Every variable has a **type** that decides its size (in bytes) and how its bits are read. In C you must declare the type before using a variable.")
                code("c", """
                    int age = 21;           // usually 4 bytes
                    char letter = 'A';      // 1 byte, actually the number 65
                    float pi = 3.14f;       // 4 bytes, single precision
                    double e = 2.71828;     // 8 bytes
                    unsigned int u = 4000000000u;

                    printf("%d %c %.2f %zu\n", age, letter, pi, sizeof(double));
                """)
                h("Format specifiers you'll use a lot")
                bullets("`%d` signed int", "`%u` unsigned", "`%c` character", "`%s` string", "`%f` float/double", "`%x` hexadecimal", "`%p` pointer address", "`%zu` sizeof result")
                h("Integer overflow")
                p("Types have limits. A 32-bit `int` only goes up to 2,147,483,647. For **unsigned** types, going past the max *wraps around* back to 0. For **signed** types, overflow is *undefined behavior*: the compiler is allowed to do literally anything.")
                code("c", """
                    unsigned char x = 255;
                    x = x + 1;          // x is now 0 (wrap around)
                """)
                visual(VisualKind.BINARY)
                warn("Integer overflow is the root of many security bugs, like when computing buffer sizes: `malloc(n * sizeof(item))` with a huge n can wrap to a tiny number.")

                mcq("What is `sizeof(char)` in C?", listOf("1", "2", "4", "Depends on the compiler"), 0, "The C standard guarantees sizeof(char) == 1.")
                mcq("Format specifier for printing hex?", listOf("%d", "%h", "%x", "%s"), 2, "`%x` prints in base 16.")
                tf("Overflowing a signed int is undefined behavior in C.", true, "Only unsigned types are guaranteed to wrap around.")
                output("What does it print?", """
                    unsigned char x = 250;
                    x += 10;
                    printf("%d", x);
                """, "4", why = "250 + 10 = 260, and 260 mod 256 = 4.")
                output("What does it print?", """
                    char c = 'A' + 2;
                    printf("%c", c);
                """, "C", why = "'A' is 65, plus 2 is 67 which is 'C'.")
                fill("Print the address of variable x:", "printf(\"___\", (void*)&x);", listOf("%d", "%s", "%p", "%c"), 2, "`%p` is for pointers/addresses.")

                cyber {
                    blue("CWE-190 (Integer Overflow) is in the CWE Top 25. Use checks like `__builtin_mul_overflow` or validate bounds before allocating.")
                    red("Classic trick: pass a negative or huge length so the size math wraps, the allocation ends up tiny while the copy stays big, and boom, heap overflow. Practice on legal labs like pwn.college.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }

            lesson("c-control", "Branches & Loops", "if, switch, for, while", 10) {
                h("Branching")
                code("c", """
                    int score = 85;
                    if (score >= 90) {
                        printf("A\n");
                    } else if (score >= 80) {
                        printf("B\n");
                    } else {
                        printf("C\n");
                    }
                """)
                p("In C, a condition is **true** if it's not zero. There was no built-in boolean type before C99 (`<stdbool.h>`).")
                h("Loops")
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
                    switch (option) {
                        case 1: puts("Start"); break;
                        case 2: puts("Quit"); break;
                        default: puts("Unknown");
                    }
                """)
                warn("Forgetting `break` in a switch causes *fall-through*: execution keeps going into the next case.")
                fun_("The `if (x = 5)` bug (assignment, not comparison) is always true. Someone tried to sneak a backdoor into the Linux kernel in 2003 with this exact trick: `if ((options == (__WCLONE|__WALL)) && (current->uid = 0))`.")

                mcq("How many times does this loop run? `for (int i = 0; i < 10; i += 3)`", listOf("3", "4", "10", "Forever"), 1, "i = 0, 3, 6, 9 → 4 times.")
                output("What does it print?", """
                    int x = 0;
                    if (x = 5) printf("yes");
                    else printf("no");
                """, "yes", why = "`x = 5` is an assignment that evaluates to 5 (not zero), so it's true.")
                tf("Without `break`, the next case in a switch also runs.", true, "That's called fall-through.")
                fill("Print 1 through 5:", "for (int i = 1; i ___ 5; i++) printf(\"%d\", i);", listOf("<", "<=", ">", "=="), 1, "You need `<=` so 5 gets printed too.")
                arrange("Build a countdown 3..1:", "int n = 3;", "while (n > 0) {", "    printf(\"%d\\n\", n);", "    n--;", "}", why = "Initialize, check, print, then decrement.")

                cyber {
                    blue("Logic slip-ups in conditions (like `=` vs `==`) can open auth bypasses. Turn on `-Wall` (the -Wparentheses warning) and use static analyzers like `cppcheck` or `clang --analyze`.")
                    red("When reversing, a `cmp` + `jXX` pattern in assembly is an if/loop. Flipping one conditional jump can bypass a license check, that's the heart of crackme practice.")
                }
                source(Sources.WIKIBOOKS_C)
            }

            lesson("c-functions", "Functions & Scope", "Parameters, return, and stack frames", 10) {
                h("Defining a function")
                code("c", """
                    int add(int a, int b) {      // return type, name, parameters
                        return a + b;
                    }

                    int main(void) {
                        int result = add(2, 3);
                        printf("%d\n", result);   // 5
                    }
                """)
                p("C uses **pass by value**: a function gets a *copy* of each argument. Changing a parameter doesn't change the original variable, unless you pass a pointer.")
                h("Scope & lifetime")
                bullets(
                    "Local variables live on the **stack** and vanish when the function returns.",
                    "Global/`static` variables live for the whole program.",
                    "Never return a pointer to a local variable!",
                )
                code("c", """
                    int *bad(void) {
                        int x = 42;
                        return &x;   // BUG: x is gone after return
                    }
                """)
                info("Every function call creates a **stack frame** holding local variables, the saved base pointer, and the return address. You'll see it up close in the Assembly track.")
                visual(VisualKind.STACK_OVERFLOW)

                mcq("C passes function arguments...", listOf("By reference", "By value", "By name", "Randomly"), 1, "Always a copy; even pointers get their value (the address) copied.")
                output("What does it print?", """
                    void change(int x) { x = 99; }
                    int main(void) {
                        int a = 1;
                        change(a);
                        printf("%d", a);
                    }
                """, "1", why = "`change` only modifies its copy.")
                tf("Local variables are stored on the stack and disappear when the function returns.", true, "That's why returning the address of a local is dangerous.")
                fill("A function that returns nothing has the type:", "___ greet(void) { puts(\"hi\"); }", listOf("int", "void", "null", "empty"), 1, "`void` means no return value.")
                mcq("What's stored in a stack frame?", listOf("Only program code", "Local variables & return address", "Open files", "The heap"), 1, "A frame holds locals, the saved rbp, and the return address.")

                cyber {
                    blue("Stack canaries (`-fstack-protector`) put a random value before the return address; if it changes, the program gets killed before `ret`.")
                    red("The return address on the stack is the main target of stack buffer overflow exploits: overwrite it and you control where execution goes (check out the Buffer Overflow lab).")
                }
                source(Sources.WIKIBOOKS_C)
            }
        },

        module("Memory & Security") {
            lesson("c-arrays", "Arrays & Strings", "Null terminators and off-by-one", 12) {
                h("Arrays")
                code("c", """
                    int scores[5] = {90, 80, 70, 60, 50};
                    printf("%d\n", scores[0]);    // 90
                    printf("%zu\n", sizeof(scores) / sizeof(scores[0]));  // 5
                """)
                p("Indexes start at **0**. C **does not check array bounds**: writing `scores[5]` silently stomps on other memory.")
                h("String = char array + '\\0'")
                code("c", """
                    char name[6] = "Sinta";  // 5 letters + '\0' = 6 bytes
                    printf("%s has %zu letters\n", name, strlen(name));
                """)
                warn("`gets()` and unbounded `strcpy()` are the legendary sources of buffer overflows. Use `fgets()` and `snprintf()`.")
                code("c", """
                    char buf[16];
                    fgets(buf, sizeof buf, stdin);      // safe: limited to buffer size
                    buf[strcspn(buf, "\n")] = '\0';     // strip the newline
                """)
                visual(VisualKind.STACK_OVERFLOW)

                mcq("Last index of `int a[10]`?", listOf("10", "9", "11", "0"), 1, "Indexes 0 through 9.")
                mcq("How many bytes does the string \"halo\" need?", listOf("4", "5", "8", "3"), 1, "4 letters + 1 null terminator.")
                tf("C automatically stops the program if you write past the end of an array.", false, "There's no bounds checking; that's where buffer overflows come from.")
                fill("Read input safely:", "char buf[32];\n___(buf, sizeof buf, stdin);", listOf("gets", "fgets", "scanf", "strcpy"), 1, "`fgets` caps how many bytes get read.")
                output("What does it print?", """
                    char s[] = "rust";
                    printf("%zu", sizeof(s));
                """, "5", why = "sizeof counts the '\\0' too, so 5.")

                cyber(lab = "Open the \"Buffer Overflow & Canary\" lab to watch oversized input overwrite the return address.") {
                    blue("CWE-787 (Out-of-bounds Write) is #1 in the CWE Top 25. Mitigations: bounded functions, AddressSanitizer (`-fsanitize=address`) while testing, and fuzzing (AFL++, libFuzzer).")
                    blue("Runtime detection: a crash saying `*** stack smashing detected ***` means the canary did its job and something fishy happened.")
                    red("Classic stack buffer overflow: input longer than the buffer overwrites the saved RBP and then the return address. Only practice on legal targets: picoCTF, pwn.college, OverTheWire (Narnia/Protostar).")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE); source(Sources.OWASP)
            }

            lesson("c-pointers", "Pointers", "Addresses, dereferencing, and pointer math", 15) {
                h("What's a pointer?")
                p("A pointer is a variable that stores the **memory address** of another variable. `&` gets an address, `*` gets the value at an address (*dereference*).")
                code("c", """
                    int a = 10;
                    int *p = &a;     // p holds the address of a
                    *p = 42;         // change a through p
                    printf("%d\n", a);   // 42
                """)
                visual(VisualKind.POINTER)
                h("Pointers as parameters")
                code("c", """
                    void swap(int *x, int *y) {
                        int t = *x;
                        *x = *y;
                        *y = t;
                    }
                    // swap(&a, &b);
                """)
                h("Pointer arithmetic")
                p("`p + 1` moves forward by the **size of the pointed-to type**, not 1 byte. An array name also *decays* into a pointer to its first element, so `arr[i]` is the same as `*(arr + i)`.")
                warn("Dereferencing a `NULL` or *dangling* pointer will crash, or worse: read/write random memory.")
                video("XISnO2YhnsY", "Pointers - CS50 Shorts", "CS50")

                mcq("Which operator gets a variable's address?", listOf("*", "&", "->", "#"), 1, "`&x` = the address of x.")
                output("What does it print?", """
                    int a = 5;
                    int *p = &a;
                    *p = *p * 2;
                    printf("%d", a);
                """, "10", why = "p points at a, so a gets doubled.")
                output("What does it print?", """
                    int arr[] = {10, 20, 30};
                    int *p = arr;
                    printf("%d", *(p + 2));
                """, "30", why = "p + 2 points at the third element.")
                tf("If p is an int* and int is 4 bytes, p + 1 moves 4 bytes.", true, "Pointer arithmetic scales by the type's size.")
                fill("Swap values through pointers:", "void swap(int *x, int *y) {\n    int t = ___;\n    *x = *y;\n    *y = t;\n}", listOf("x", "&x", "*x", "**x"), 2, "Save the value x points to, which is `*x`.")
                mcq("`arr[i]` is the same as...", listOf("&arr + i", "*(arr + i)", "arr * i", "*arr + i"), 1, "That's literally how C defines array indexing.")

                cyber {
                    blue("Pointer bugs (NULL dereference CWE-476, use-after-free CWE-416) dominate CVEs in C software. Lots of orgs now push memory-safe languages like Rust for new code.")
                    red("An arbitrary write primitive, meaning writing a chosen value to a chosen address, usually comes from an attacker-controlled pointer. Classic targets: GOT entries or function pointers.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }

            lesson("c-memory", "Dynamic Memory", "malloc, free, and heap bugs", 12) {
                h("Stack vs Heap")
                bullets(
                    "**Stack**: automatic, fast, limited size, gone when the function ends.",
                    "**Heap**: manual via `malloc`/`free`, flexible size, lives until you `free` it.",
                )
                code("c", """
                    #include <stdlib.h>

                    int n = 10;
                    int *data = malloc(n * sizeof *data);
                    if (data == NULL) { perror("malloc"); return 1; }

                    for (int i = 0; i < n; i++) data[i] = i * i;

                    free(data);
                    data = NULL;   // avoid a dangling pointer
                """)
                h("Famous heap bugs")
                bullets(
                    "**Memory leak**: forgot to `free`, memory keeps growing.",
                    "**Use-after-free**: using a pointer after it's been `free`d.",
                    "**Double free**: calling `free` twice on the same pointer.",
                    "**Heap overflow**: writing past the end of an allocated block.",
                )
                tip("Valgrind and AddressSanitizer (`-fsanitize=address -g`) catch all of the above while testing.")
                h("struct")
                code("c", """
                    typedef struct {
                        char name[32];
                        int level;
                    } Player;

                    Player *p = malloc(sizeof *p);
                    p->level = 1;      // -> accesses a field through a pointer
                """)

                mcq("Which function releases heap memory?", listOf("delete", "free", "release", "dispose"), 1, "`free(ptr)`.")
                tf("Using a pointer after free is called use-after-free.", true, "One of the most exploited bug types in browsers.")
                mcq("What should you check after malloc?", listOf("Whether it returned NULL", "Whether it returned 0x1000", "No need to check", "The stack size"), 0, "malloc returns NULL when it fails.")
                fill("Access a field through a struct pointer:", "Player *p = ...;\np___level = 5;", listOf(".", "->", "::", "*"), 1, "`p->level` is the same as `(*p).level`.")
                arrange("Safe order for using the heap:", "int *d = malloc(4 * sizeof *d);", "if (d == NULL) return 1;", "d[0] = 7;", "free(d);", "d = NULL;", why = "Allocate, check, use, free, then null the pointer.")

                cyber {
                    blue("Modern allocators (glibc tcache, Windows Segment Heap) have integrity checks that catch double frees. Hardened allocators like Scudo (default on Android) or mimalloc secure mode help too.")
                    red("Browser use-after-frees are often exploited with *heap grooming*: refilling the freed block with attacker-controlled data. Learn the concepts with how2heap (shellphish's open source repo) in a lab setup.")
                }
                source(Sources.WIKIBOOKS_C); source(Sources.CWE)
            }
        }
    ),
)
