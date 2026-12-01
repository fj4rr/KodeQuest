package com.kodequest.app.data.content

import com.kodequest.app.data.Track
import com.kodequest.app.data.TrackId
import com.kodequest.app.data.VisualKind

/** English version of [AsmTrack]. Lesson IDs must match so progress carries over. */
val AsmTrackEn = Track(
    id = TrackId.ASM,
    title = "Assembly & Reverse Engineering",
    tagline = "Talk straight to the CPU",
    description = "Learn x86-64 so you can read what the CPU actually runs. A core skill for malware analysis, finding bugs in binaries without source code, and beating crackmes/CTFs.",
    icon = "ASM",
    sources = listOf(Sources.WIKIBOOKS_X86, Sources.RE4B, Sources.PC_ASM, Sources.GHIDRA, Sources.YARA, Sources.MITRE_ATTACK),
    modules = listOf(
        module("Machine Language") {
            lesson("asm-binary", "Binary, Hex & Endianness", "How the CPU sees data", 10) {
                h("It's all just bits")
                p("The CPU only understands **bits** (0/1). 8 bits = 1 **byte**. Programmers write bytes in **hexadecimal** (base 16) because 1 hex digit = exactly 4 bits.")
                visual(VisualKind.BINARY)
                code("text", """
                    Decimal   Binary       Hex
                    10        0000 1010    0x0A
                    65        0100 0001    0x41  ('A')
                    255       1111 1111    0xFF
                """)
                h("Negative numbers: two's complement")
                p("To make -x: flip all the bits, then add 1. So in 8 bits, `0xFF` can mean **255** (unsigned) or **-1** (signed). The instruction decides how it's read.")
                h("Little-endian")
                p("x86 stores the **smallest** byte first. The 32-bit value `0x12345678` sits in memory as `78 56 34 12`.")
                tip("When a hex dump makes an address look \"backwards\", remember little-endian!")
                video("4gwYkEK0gOk", "Assembly Language in 100 Seconds", "Fireship")

                mcq("0x1F in decimal?", listOf("15", "31", "32", "16"), 1, "1×16 + 15 = 31.")
                output("Write 200 in hex (format 0x..):", "decimal: 200", "0xC8", "0xc8", "C8", "c8", why = "200 = 12×16 + 8 → C8.")
                mcq("The byte `0xFF` as a signed 8-bit value is...", listOf("255", "-1", "-127", "0"), 1, "Two's complement: 0xFF = -1.")
                mcq("How is 0xDEADBEEF stored in little-endian memory?", listOf("DE AD BE EF", "EF BE AD DE", "BE EF DE AD", "FE EB DA ED"), 1, "The lowest byte (EF) goes first.")
                tf("1 hex digit represents 4 bits.", true, "16 = 2⁴.")

                cyber {
                    blue("Forensic analysts read hex dumps to spot *magic bytes*: `4D 5A` (\"MZ\") = Windows executable, `7F 45 4C 46` = ELF, `50 4B` = ZIP/APK/DOCX.")
                    red("When writing payloads, addresses go in little-endian. Null bytes (`0x00`) often cut strings short in functions like strcpy, so payloads have to avoid them (bad characters).")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.PC_ASM)
            }

            lesson("asm-registers", "Registers & Basic Instructions", "mov, add, sub, xor in x86-64", 14) {
                h("Registers: the CPU's super-fast variables")
                bullets(
                    "`rax` accumulator, also where a function's **return value** goes",
                    "`rbx`, `rcx`, `rdx`, `rsi`, `rdi`, `r8`–`r15` general purpose",
                    "`rsp` stack pointer (top of the stack)",
                    "`rbp` base pointer (base of the function frame)",
                    "`rip` instruction pointer (next instruction)",
                )
                p("`eax` is the lower 32 bits of `rax`, `ax` the lower 16, `al` the lower 8. Writing to `eax` automatically zeroes the upper 32 bits of `rax`.")
                h("Intel syntax")
                code("asm", """
                    mov rax, 5        ; rax = 5   (destination, source)
                    mov rbx, rax      ; rbx = rax
                    add rax, 10       ; rax = rax + 10
                    sub rbx, 2        ; rbx = rbx - 2
                    imul rax, rbx     ; rax = rax * rbx
                    xor rcx, rcx      ; rcx = 0 (quick trick)
                    mov [rbp-8], rax  ; store to memory (local variable)
                """)
                info("There are two syntaxes: **Intel** (`mov rax, 5`, used by Ghidra/IDA/Windows) and **AT&T** (`movq ${'$'}5, %rax`, default in GNU objdump/gdb). Use `objdump -M intel` for Intel.")
                visual(VisualKind.X86_CPU)
                video("pVQNkCVs_Uk", "x86-64 Assembly Crash Course", "YouTube")

                mcq("Which register holds a function's return value (System V/Windows x64)?", listOf("rbx", "rax", "rsp", "rip"), 1, "Convention: the result goes in rax.")
                output("What is rax at the end?", """
                    mov rax, 6
                    mov rbx, 4
                    add rax, rbx
                    sub rax, 3
                """, "7", why = "6 + 4 - 3 = 7.")
                mcq("What does `xor eax, eax` do?", listOf("eax = 1", "eax = 0", "eax doesn't change", "Error"), 1, "x XOR x = 0; a short instruction compilers love.")
                tf("In Intel syntax, the first operand is the destination.", true, "`mov destination, source`.")
                fill("Double the value in rax:", "___ rax, rax", listOf("mov", "add", "xor", "cmp"), 1, "rax + rax = 2 × rax.")
                output("What is rax?", """
                    mov rax, 3
                    imul rax, rax
                    add rax, 1
                """, "10", why = "3 × 3 + 1 = 10.")

                cyber {
                    blue("Malware analysts recognize instruction patterns: a `xor byte [rsi], key` loop usually means simple string/payload decryption, a great YARA rule candidate.")
                    red("Shellcode is built from raw instructions. Tricks like `xor eax, eax` get picked because they don't produce null bytes.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B)
            }

            lesson("asm-flow", "Flags, cmp & Jumps", "What if statements and loops look like in assembly", 14) {
                h("RFLAGS")
                bullets(
                    "**ZF** (zero): the result was 0",
                    "**SF** (sign): the result was negative",
                    "**CF** (carry): unsigned overflow/borrow",
                    "**OF** (overflow): signed overflow",
                )
                p("`cmp a, b` computes `a - b` **only to set flags**, then throws the result away. `test a, b` does an AND for the flags. Then conditional jumps read those flags.")
                code("text", """
                    je / jz    jump if equal (ZF=1)
                    jne / jnz  jump if not equal (ZF=0)
                    jl / jg    less / greater (signed)
                    jb / ja    below / above (unsigned)
                """)
                h("C if → assembly")
                code("c", """
                    if (x == 1337) win(); else lose();
                """)
                code("asm", """
                    cmp edi, 1337
                    jne .lose
                    call win
                    jmp .done
                .lose:
                    call lose
                .done:
                """)
                h("Loops")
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
                tip("In the x86 CPU Lab, pick the \"Password check (mini crackme)\" sample and tweak the input until rax = 1!")

                mcq("`cmp rax, rbx` actually computes...", listOf("rax + rbx", "rax - rbx (flags only)", "rax AND rbx", "rax * rbx"), 1, "cmp = sub without storing the result.")
                mcq("Which jump is for a **signed** 'less than'?", listOf("jb", "jl", "ja", "jz"), 1, "jl for signed, jb for unsigned.")
                tf("After `cmp eax, eax`, ZF is 1.", true, "eax - eax = 0, so ZF=1.")
                fill("Jump to .fail if the password doesn't match:", "cmp eax, 0x1337\n___ .fail", listOf("je", "jne", "jmp", "call"), 1, "jne = jump if not equal.")
                arrange("Build a loop counting down from 3:", "mov ecx, 3", ".again:", "dec ecx", "jnz .again", why = "Set the counter, label, decrement, repeat while not zero.")

                cyber(lab = "Open the x86 CPU Lab → the mini crackme sample, and find the right input.") {
                    blue("Sandbox evasion analysis: malware often uses `cmp` + `jne` to check if it's running in a VM (like with the `cpuid` instruction). Spotting the pattern helps analysts build detections.")
                    red("Patching: swapping `jne` (opcode 0x75) for `je` (0x74) or `nop` flips the check. A classic crackme move, only do it on your own software or CTF challenges.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B)
            }
        },

        module("Reverse Engineering") {
            lesson("asm-stack", "Stack, call & Calling Conventions", "Prologue, epilogue, and function arguments", 15) {
                h("The stack grows down")
                p("`push` subtracts 8 from `rsp` and writes the value; `pop` reads it and adds 8 back. `call` pushes the **return address** and jumps; `ret` pops it back.")
                code("asm", """
                    function:
                        push rbp          ; prologue: save the old frame
                        mov rbp, rsp      ; new frame
                        sub rsp, 16       ; room for local variables
                        ...
                        leave             ; = mov rsp, rbp ; pop rbp
                        ret               ; jump to the return address
                """)
                h("Calling conventions")
                bullets(
                    "**System V (Linux/macOS)**: args in `rdi, rsi, rdx, rcx, r8, r9`, the rest on the stack.",
                    "**Windows x64**: args in `rcx, rdx, r8, r9` + 32 bytes of *shadow space*.",
                    "The return value goes in `rax` on both.",
                )
                visual(VisualKind.X86_CPU)
                visual(VisualKind.STACK_OVERFLOW)
                info("Frame layout from high to low addresses: extra args → **return address** → saved rbp → local variables (buffers). That's why overflowing a local buffer can reach the return address.")

                mcq("On Linux x86-64, a function's first argument goes in...", listOf("rax", "rdi", "rcx", "rsp"), 1, "System V: rdi, rsi, rdx, rcx, r8, r9.")
                mcq("First argument on Windows x64?", listOf("rdi", "rcx", "rdx", "rax"), 1, "Windows: rcx, rdx, r8, r9.")
                tf("`push` increases rsp.", false, "The stack grows down: push decreases rsp.")
                mcq("What does `call` push onto the stack?", listOf("The value of rax", "The return address", "The first argument", "rbp"), 1, "The address of the instruction right after the call.")
                output("If rsp = 0x1000, what is rsp after `push rax`? (format 0x...)", "push rax", "0xFF8", "0xff8", "0x0FF8", "0x0ff8", why = "0x1000 - 8 = 0xFF8.")

                cyber {
                    blue("Modern mitigations: stack canaries, NX/DEP (non-executable stack), ASLR (randomized addresses), and Intel CET shadow stacks that keep a hardware copy of return addresses.")
                    red("Return-Oriented Programming (ROP) chains together code snippets ending in `ret` (*gadgets*) to get around NX. Learn it at ROP Emporium or pwn.college.")
                }
                source(Sources.WIKIBOOKS_X86); source(Sources.RE4B); source(Sources.PC_ASM)
            }

            lesson("asm-tools", "The Reverse Engineering Toolkit", "file, strings, objdump, gdb, Ghidra", 15) {
                h("Static vs dynamic analysis")
                bullets(
                    "**Static**: reading a binary without running it (strings, disassembler, decompiler).",
                    "**Dynamic**: running it in a controlled environment and watching (debugger, strace, sandbox).",
                )
                h("The basic workflow")
                code("bash", """
                    file ./target                  # file type, architecture, stripped?
                    strings -n 6 ./target | less   # interesting text: URLs, messages, passwords
                    checksec --file=./target       # mitigations: NX, PIE, canary, RELRO
                    objdump -d -M intel ./target | less
                    gdb ./target                   # break main, run, ni, info registers
                """)
                h("Ghidra")
                p("Ghidra is the NSA's open source RE suite (Apache-2.0). Its killer feature is the **decompiler** that turns assembly back into pseudo-C. Alternatives: Cutter/rizin, radare2, and x64dbg (Windows).")
                tip("First steps in Ghidra: find `main` (or entry → `__libc_start_main`), check *Defined Strings*, then follow cross-references (XREFs) from interesting strings.")
                h("Common compiler patterns")
                code("asm", """
                    ; for (int i = 0; i < n; i++) sum += arr[i];
                    mov eax, DWORD PTR [rdi+rcx*4]   ; arr[i], 4 = sizeof(int)
                    add edx, eax
                    add rcx, 1
                    cmp rcx, rsi
                    jl  .loop
                """)
                video("a9W3awW3ijE", "x86/x86-64 Assembly Introduction", "YouTube")

                mcq("Which tool shows the readable text inside a binary?", listOf("file", "strings", "ls", "chmod"), 1, "`strings` looks for runs of printable characters.")
                mcq("Which Ghidra feature turns assembly into pseudo-C?", listOf("Debugger", "Decompiler", "Assembler", "Linker"), 1, "The decompiler.")
                tf("Dynamic analysis means running the sample and watching what it does.", true, "Do it in an isolated VM!")
                fill("Disassemble with Intel syntax:", "objdump -d ___ ./a.out", listOf("-intel", "-M intel", "--syntax=att", "-S"), 1, "`-M intel`.")
                mcq("`[rdi+rcx*4]` is most likely accessing...", listOf("A string", "The rcx-th element of an int array", "A function", "A flag register"), 1, "Scale 4 = size of an int.")

                cyber {
                    blue("Malware triage: hash → check reputation → `strings`/FLOSS for IOCs (domains, IPs, mutexes) → dig in with Ghidra → write YARA rules and EDR detections.")
                    blue("Always analyze samples in an isolated VM with no shared folders, with snapshots, and with networking pointed at INetSim/FakeNet.")
                    red("Red teams use RE to find bugs in closed-source software (diffing Patch Tuesday binaries to find freshly fixed bugs = *1-days*). Always within a clear scope and permission.")
                }
                source(Sources.GHIDRA); source(Sources.RE4B)
            }

            lesson("asm-malware", "Crackmes, Patching & Detection", "An ethical RE case study", 15) {
                h("Taking apart a crackme")
                p("A crackme is a tiny program made to be cracked. The flow: find the check function, understand the algorithm, then find the right input (*keygen*) or flip the jump (*patch*).")
                code("asm", """
                    mov  edi, DWORD PTR [rbp-4]   ; user input
                    xor  edi, 0x55
                    cmp  edi, 0x56C               ; 1388
                    jne  .wrong
                """)
                p("Reversed: `input XOR 0x55 == 0x56C` → `input = 0x56C XOR 0x55 = 0x539 = 1337`. XOR undoes itself.")
                visual(VisualKind.X86_CPU)
                h("From analysis to detection (blue team)")
                code("yara", """
                    rule Example_XOR_Loader
                    {
                        meta:
                            description = "Educational example: XOR decryption loop + suspicious string"
                        strings:
                            ${'$'}s1 = "VirtualAlloc" ascii
                            ${'$'}x1 = { 80 34 ?? 55 }   // xor byte [reg+reg], 0x55
                        condition:
                            uint16(0) == 0x5A4D and all of them
                    }
                """, "a simple YARA rule")
                warn("Ethics: only reverse your own software, CTF challenges, malware samples in an isolated lab, or with permission. Breaking licenses/DRM or sharing cracks can be illegal.")
                video("Z1AvA28-3AI", "x86 Assembly Crash Course", "YouTube")

                output("input XOR 0x10 == 0x31. What's the input (hex, 0x..)?", "cmp (input ^ 0x10), 0x31", "0x21", why = "0x31 XOR 0x10 = 0x21.")
                mcq("The short `jne` opcode is 0x75. Which patch flips its logic?", listOf("0x74 (je)", "0x90 (nop)", "0xC3 (ret)", "0xCC (int3)"), 0, "0x74 = je, the opposite of jne.")
                tf("XOR-ing with the same key twice gives you the original data back.", true, "(a ^ k) ^ k = a.")
                mcq("In YARA, `uint16(0) == 0x5A4D` checks for...", listOf("A ZIP file", "The 'MZ' header of a Windows executable", "File size", "Entropy"), 1, "MZ in little-endian = 0x5A4D.")
                fill("YARA condition so every string has to match:", "condition:\n    ___ of them", listOf("any", "all", "none", "each"), 1, "`all of them`.")

                cyber(lab = "Try the x86 CPU Lab → \"Password check\" and prove the answer is 1337.") {
                    blue("RE results become IOCs and YARA/Sigma rules shared with the community (for example through MISP). Map behaviors to MITRE ATT&CK, like T1027 Obfuscated Files or Information for XOR-ed payloads.")
                    red("Red teams build custom payloads to dodge static signatures, which pushes blue teams toward behavior-based detection. Understanding both sides makes you a better analyst.")
                    red("Legal practice platforms: crackmes.one, picoCTF (Reverse Engineering category), the yearly Flare-On Challenge, and pwn.college.")
                }
                source(Sources.RE4B); source(Sources.YARA); source(Sources.MITRE_ATTACK)
            }
        }
    ),
)
