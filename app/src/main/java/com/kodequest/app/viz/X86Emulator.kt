package com.kodequest.app.viz

import com.kodequest.app.data.I18n
import com.kodequest.app.data.tr

/**
 * Emulator x86-64 mini (sintaks Intel) untuk tujuan edukasi.
 * Mendukung subset instruksi yang paling sering muncul saat reverse engineering:
 * mov, lea, add, sub, imul, inc, dec, neg, xor, and, or, not, shl, shr, cmp, test,
 * jmp, je/jz, jne/jnz, jl, jle, jg, jge, jb, jae, push, pop, call, ret, nop, hlt.
 * Memori hanya berupa slot 8 byte (qword) yang diakses lewat [reg], [reg+imm], [reg-imm].
 */
object X86 {
    val REGISTERS = listOf("rax", "rbx", "rcx", "rdx", "rsi", "rdi", "rbp", "rsp", "r8", "r9")
    private val ALIASES = mapOf(
        "eax" to "rax", "ebx" to "rbx", "ecx" to "rcx", "edx" to "rdx",
        "esi" to "rsi", "edi" to "rdi", "ebp" to "rbp", "esp" to "rsp",
        "r8d" to "r8", "r9d" to "r9",
    )
    const val STACK_TOP = 0x7FFF_F000L
    const val MAX_STEPS = 2000

    sealed interface Operand {
        data class Reg(val name: String, val is32: Boolean) : Operand
        data class Imm(val value: Long) : Operand
        data class Mem(val base: String, val offset: Long) : Operand
        data class Label(val name: String) : Operand
    }

    data class Instr(val op: String, val args: List<Operand>, val line: Int, val text: String)

    data class Program(val instrs: List<Instr>, val labels: Map<String, Int>)

    class ParseError(val line: Int, message: String) : Exception(tr("Baris", "Line") + " ${line + 1}: $message")

    data class Flags(val zf: Boolean = false, val sf: Boolean = false, val cf: Boolean = false, val of: Boolean = false)

    data class State(
        val regs: Map<String, Long>,
        val flags: Flags = Flags(),
        val memory: Map<Long, Long> = emptyMap(),
        val ip: Int = 0,
        val halted: Boolean = false,
        val steps: Int = 0,
        val changed: Set<String> = emptySet(),
        val message: String = tr("Siap. Tekan Step untuk menjalankan satu instruksi.", "Ready. Hit Step to run one instruction."),
        val error: String? = null,
    ) {
        fun reg(name: String): Long = regs[name] ?: 0L
    }

    fun initialState(): State = State(
        regs = REGISTERS.associateWith { 0L } + ("rsp" to STACK_TOP) + ("rbp" to STACK_TOP),
    )

    private val twoOps = setOf("mov", "lea", "add", "sub", "imul", "xor", "and", "or", "cmp", "test", "shl", "shr")
    private val oneOps = setOf("inc", "dec", "neg", "not", "push", "pop")
    private val jumps = setOf("jmp", "je", "jz", "jne", "jnz", "jl", "jle", "jg", "jge", "jb", "jae", "call")
    private val zeroOps = setOf("ret", "nop", "hlt", "leave")

    fun parse(source: String): Program {
        val instrs = mutableListOf<Instr>()
        val labels = mutableMapOf<String, Int>()
        source.lines().forEachIndexed { lineNo, raw ->
            var line = raw.substringBefore(';').substringBefore('#').trim()
            if (line.isEmpty()) return@forEachIndexed
            while (true) {
                val m = Regex("^([A-Za-z_.][\\w.]*):").find(line) ?: break
                val name = m.groupValues[1]
                if (name in labels) throw ParseError(lineNo, tr("label '$name' didefinisikan dua kali", "label '$name' is defined twice"))
                labels[name] = instrs.size
                line = line.substring(m.range.last + 1).trim()
            }
            if (line.isEmpty()) return@forEachIndexed
            val op = line.substringBefore(' ').lowercase()
            val rest = line.substringAfter(' ', "").trim()
            val args = if (rest.isEmpty()) emptyList() else splitArgs(rest).map { parseOperand(it, lineNo, op in jumps) }
            val expected = when (op) {
                in twoOps -> 2
                in oneOps -> 1
                in jumps -> 1
                in zeroOps -> 0
                else -> throw ParseError(lineNo, tr("instruksi '$op' belum didukung", "instruction '$op' isn't supported yet"))
            }
            if (args.size != expected) throw ParseError(lineNo, tr("'$op' butuh $expected operand, ditemukan ${args.size}", "'$op' needs $expected operand(s), found ${args.size}"))
            instrs += Instr(op, args, lineNo, line)
        }
        instrs.forEach { ins ->
            ins.args.filterIsInstance<Operand.Label>().forEach {
                if (it.name !in labels) throw ParseError(ins.line, tr("label '${it.name}' tidak ditemukan", "label '${it.name}' not found"))
            }
        }
        return Program(instrs, labels)
    }

    private fun splitArgs(s: String): List<String> {
        val out = mutableListOf<String>()
        var depth = 0
        val cur = StringBuilder()
        for (ch in s) {
            when {
                ch == '[' -> { depth++; cur.append(ch) }
                ch == ']' -> { depth--; cur.append(ch) }
                ch == ',' && depth == 0 -> { out += cur.toString().trim(); cur.clear() }
                else -> cur.append(ch)
            }
        }
        if (cur.isNotBlank()) out += cur.toString().trim()
        return out
    }

    private fun parseNumber(s: String): Long? {
        val t = s.trim().lowercase()
        val neg = t.startsWith("-")
        val body = t.removePrefix("-").removePrefix("+")
        val v = when {
            body.startsWith("0x") -> body.substring(2).toLongOrNull(16)
            body.endsWith("h") && body.length > 1 -> body.dropLast(1).toLongOrNull(16)
            body.length == 3 && body.startsWith("'") && body.endsWith("'") -> body[1].code.toLong()
            else -> body.toLongOrNull()
        } ?: return null
        return if (neg) -v else v
    }

    private fun parseOperand(raw: String, line: Int, isJump: Boolean): Operand {
        val s = raw.trim().removePrefix("qword ptr").removePrefix("dword ptr").removePrefix("QWORD PTR").removePrefix("DWORD PTR").trim()
        val lower = s.lowercase()
        if (lower in REGISTERS) return Operand.Reg(lower, false)
        ALIASES[lower]?.let { return Operand.Reg(it, true) }
        parseNumber(s)?.let { return Operand.Imm(it) }
        if (s.startsWith("[") && s.endsWith("]")) {
            val inner = s.substring(1, s.length - 1).replace(" ", "").lowercase()
            val m = Regex("^([a-z0-9]+)(([+-])(0x[0-9a-f]+|\\d+))?$").find(inner)
                ?: throw ParseError(line, tr("alamat memori '$s' tidak valid (contoh: [rbp-8])", "invalid memory address '$s' (example: [rbp-8])"))
            val base = ALIASES[m.groupValues[1]] ?: m.groupValues[1]
            if (base !in REGISTERS) throw ParseError(line, tr("register '$base' tidak dikenal", "unknown register '$base'"))
            val off = if (m.groupValues[2].isEmpty()) 0L else {
                val n = parseNumber(m.groupValues[4]) ?: 0L
                if (m.groupValues[3] == "-") -n else n
            }
            return Operand.Mem(base, off)
        }
        if (isJump && Regex("^[A-Za-z_.][\\w.]*$").matches(s)) return Operand.Label(s)
        throw ParseError(line, tr("operand '$raw' tidak dikenali", "can't understand operand '$raw'"))
    }

    private fun State.read(op: Operand): Long = when (op) {
        is Operand.Reg -> if (op.is32) reg(op.name) and 0xFFFF_FFFFL else reg(op.name)
        is Operand.Imm -> op.value
        is Operand.Mem -> memory[reg(op.base) + op.offset] ?: 0L
        is Operand.Label -> 0L
    }

    private fun State.write(op: Operand, value: Long): State = when (op) {
        is Operand.Reg -> {
            val v = if (op.is32) value and 0xFFFF_FFFFL else value
            copy(regs = regs + (op.name to v), changed = changed + op.name)
        }
        is Operand.Mem -> {
            val addr = reg(op.base) + op.offset
            copy(memory = memory + (addr to value), changed = changed + "mem:$addr")
        }
        else -> copy(error = tr("Tidak bisa menulis ke operand ini", "Can't write to this operand"))
    }

    private fun State.push(value: Long): State {
        val sp = reg("rsp") - 8
        return copy(regs = regs + ("rsp" to sp), memory = memory + (sp to value), changed = changed + "rsp" + "mem:$sp")
    }

    private fun State.pop(): Pair<State, Long> {
        val sp = reg("rsp")
        val v = memory[sp] ?: 0L
        return copy(regs = regs + ("rsp" to sp + 8), changed = changed + "rsp") to v
    }

    private fun arithFlags(result: Long, a: Long, b: Long, isSub: Boolean): Flags {
        val cf = if (isSub) java.lang.Long.compareUnsigned(a, b) < 0 else java.lang.Long.compareUnsigned(result, a) < 0
        val of = if (isSub) ((a xor b) and (a xor result)) < 0 else ((a xor result) and (b xor result)) < 0
        return Flags(zf = result == 0L, sf = result < 0, cf = cf, of = of)
    }

    private fun logicFlags(result: Long) = Flags(zf = result == 0L, sf = result < 0)

    fun step(program: Program, s0: State): State {
        if (s0.halted) return s0
        if (s0.steps >= MAX_STEPS) return s0.copy(halted = true, error = tr("Berhenti: lebih dari $MAX_STEPS langkah (loop tak berujung?)", "Stopped: more than $MAX_STEPS steps (infinite loop?)"))
        if (s0.ip !in program.instrs.indices) return s0.copy(halted = true, message = tr("Program selesai.", "Program finished."))
        val ins = program.instrs[s0.ip]
        val s = s0.copy(changed = emptySet(), steps = s0.steps + 1, ip = s0.ip + 1, error = null)
        val a = ins.args.getOrNull(0)
        val b = ins.args.getOrNull(1)
        fun jumpIf(cond: Boolean): State {
            val target = program.labels[(a as Operand.Label).name]!!
            return if (cond) s.copy(ip = target, message = "${ins.op}: " + tr("lompat ke", "jump to") + " ${a.name}") else s.copy(message = "${ins.op}: " + tr("kondisi salah, lanjut", "condition false, continue"))
        }
        val f = s.flags
        return when (ins.op) {
            "mov" -> s.write(a!!, s.read(b!!)).copy(message = tr("Salin ${fmt(s.read(b))} ke ${describe(a)}", "Copy ${fmt(s.read(b))} into ${describe(a)}"))
            "lea" -> {
                val m = b as? Operand.Mem ?: return s.copy(halted = true, error = tr("lea butuh operand memori", "lea needs a memory operand"))
                val addr = s.reg(m.base) + m.offset
                s.write(a!!, addr).copy(message = tr("Hitung alamat ${hex(addr)} (tanpa membaca memori)", "Compute address ${hex(addr)} (no memory read)"))
            }
            "add", "sub" -> {
                val x = s.read(a!!); val y = s.read(b!!)
                val r = if (ins.op == "add") x + y else x - y
                s.write(a, r).copy(flags = arithFlags(r, x, y, ins.op == "sub"), message = "${describe(a)} = ${fmt(x)} ${if (ins.op == "add") "+" else "-"} ${fmt(y)} = ${fmt(r)}")
            }
            "imul" -> {
                val x = s.read(a!!); val y = s.read(b!!); val r = x * y
                s.write(a, r).copy(flags = logicFlags(r), message = "${describe(a)} = ${fmt(x)} × ${fmt(y)} = ${fmt(r)}")
            }
            "inc", "dec" -> {
                val x = s.read(a!!); val r = if (ins.op == "inc") x + 1 else x - 1
                s.write(a, r).copy(flags = arithFlags(r, x, 1, ins.op == "dec").copy(cf = f.cf), message = "${describe(a)} " + tr("jadi", "becomes") + " ${fmt(r)}")
            }
            "neg" -> { val x = s.read(a!!); s.write(a, -x).copy(flags = arithFlags(-x, 0, x, true), message = "${describe(a)} = -${fmt(x)}") }
            "not" -> { val x = s.read(a!!); s.write(a, x.inv()).copy(message = tr("Balik semua bit ${describe(a)}", "Flip every bit of ${describe(a)}")) }
            "xor", "and", "or" -> {
                val x = s.read(a!!); val y = s.read(b!!)
                val r = when (ins.op) { "xor" -> x xor y; "and" -> x and y; else -> x or y }
                val note = if (ins.op == "xor" && a == b) tr(" (trik klasik untuk men-nol-kan register)", " (classic trick to zero a register)") else ""
                s.write(a, r).copy(flags = logicFlags(r), message = "${ins.op} → ${fmt(r)}$note")
            }
            "shl", "shr" -> {
                val x = s.read(a!!); val n = (s.read(b!!) and 63).toInt()
                val r = if (ins.op == "shl") x shl n else x ushr n
                s.write(a, r).copy(flags = logicFlags(r), message = tr("Geser bit ${if (ins.op == "shl") "kiri" else "kanan"} $n → ${fmt(r)}", "Shift bits ${if (ins.op == "shl") "left" else "right"} $n → ${fmt(r)}"))
            }
            "cmp" -> {
                val x = s.read(a!!); val y = s.read(b!!)
                s.copy(flags = arithFlags(x - y, x, y, true), message = tr("Bandingkan ${fmt(x)} dengan ${fmt(y)} (hitung ${fmt(x)}-${fmt(y)}, hanya set flag)", "Compare ${fmt(x)} with ${fmt(y)} (computes ${fmt(x)}-${fmt(y)}, only sets flags)"))
            }
            "test" -> { val r = s.read(a!!) and s.read(b!!); s.copy(flags = logicFlags(r), message = "test → ZF=${if (r == 0L) 1 else 0}") }
            "jmp" -> jumpIf(true)
            "je", "jz" -> jumpIf(f.zf)
            "jne", "jnz" -> jumpIf(!f.zf)
            "jl" -> jumpIf(f.sf != f.of)
            "jle" -> jumpIf(f.zf || f.sf != f.of)
            "jg" -> jumpIf(!f.zf && f.sf == f.of)
            "jge" -> jumpIf(f.sf == f.of)
            "jb" -> jumpIf(f.cf)
            "jae" -> jumpIf(!f.cf)
            "push" -> { val v = s.read(a!!); s.push(v).copy(message = tr("push ${fmt(v)} → rsp turun 8 byte", "push ${fmt(v)} → rsp goes down 8 bytes")) }
            "pop" -> { val (st, v) = s.pop(); st.write(a!!, v).copy(message = tr("pop ${fmt(v)} ke ${describe(a)} → rsp naik 8 byte", "pop ${fmt(v)} into ${describe(a)} → rsp goes up 8 bytes")) }
            "call" -> {
                val target = program.labels[(a as Operand.Label).name]!!
                s.push(s.ip.toLong()).copy(ip = target, message = tr("call ${a.name}: simpan return address (instruksi #${s.ip}) di stack", "call ${a.name}: save return address (instruction #${s.ip}) on the stack"))
            }
            "ret" -> {
                if (s.reg("rsp") >= STACK_TOP) return s.copy(halted = true, message = tr("ret dari fungsi utama → program selesai. rax = ${fmt(s.reg("rax"))}", "ret from main → program done. rax = ${fmt(s.reg("rax"))}"))
                val (st, v) = s.pop()
                st.copy(ip = v.toInt(), message = tr("ret: kembali ke instruksi #$v", "ret: back to instruction #$v"))
            }
            "leave" -> {
                val st = s.copy(regs = s.regs + ("rsp" to s.reg("rbp")), changed = setOf("rsp"))
                val (st2, v) = st.pop()
                st2.copy(regs = st2.regs + ("rbp" to v), changed = st2.changed + "rbp", message = tr("leave: mov rsp, rbp lalu pop rbp", "leave: mov rsp, rbp then pop rbp"))
            }
            "nop" -> s.copy(message = tr("nop: tidak melakukan apa-apa", "nop: does nothing"))
            "hlt" -> s.copy(halted = true, message = tr("hlt: CPU berhenti. rax = ${fmt(s.reg("rax"))}", "hlt: CPU halted. rax = ${fmt(s.reg("rax"))}"))
            else -> s.copy(halted = true, error = tr("Instruksi tidak didukung: ", "Unsupported instruction: ") + ins.op)
        }
    }

    fun run(program: Program, state: State = initialState()): State {
        var s = state
        while (!s.halted) s = step(program, s)
        return s
    }

    fun fmt(v: Long): String = if (v in -9999..9999) v.toString() else hex(v)
    fun hex(v: Long): String = "0x" + java.lang.Long.toHexString(v).uppercase()

    private fun describe(op: Operand): String = when (op) {
        is Operand.Reg -> op.name
        is Operand.Mem -> "[${op.base}${if (op.offset >= 0) "+" else ""}${op.offset}]"
        is Operand.Imm -> op.value.toString()
        is Operand.Label -> op.name
    }

    /** Contoh program siap pakai untuk Lab. */
    val samples: List<Pair<String, String>> get() = if (I18n.isEn) samplesEn else samplesId

    private val samplesId: List<Pair<String, String>> = listOf(
        "Jumlah 1..5 (loop)" to """
            ; hitung 1 + 2 + 3 + 4 + 5
                xor rax, rax      ; total = 0
                mov rcx, 1        ; i = 1
            loop:
                add rax, rcx      ; total += i
                inc rcx           ; i++
                cmp rcx, 6
                jl loop           ; ulangi selama i < 6
                ret               ; hasil di rax
        """.trimIndent(),
        "Fungsi & stack frame" to """
            ; main memanggil kuadrat(7)
            main:
                mov rdi, 7        ; argumen pertama (System V ABI)
                call kuadrat
                add rax, 1        ; hasil + 1
                ret
            kuadrat:
                push rbp          ; prolog
                mov rbp, rsp
                mov rax, rdi
                imul rax, rdi
                pop rbp           ; epilog
                ret
        """.trimIndent(),
        "Cek password (crackme mini)" to """
            ; rdi = input user, kunci rahasia = 1337 XOR 0x55
                mov rdi, 1337     ; coba ubah angka ini!
                xor rdi, 0x55
                cmp rdi, 1388
                jne gagal
                mov rax, 1        ; akses diberikan
                ret
            gagal:
                xor rax, rax      ; akses ditolak
                ret
        """.trimIndent(),
        "Variabel lokal di stack" to """
                push rbp
                mov rbp, rsp
                sub rsp, 16           ; ruang 2 variabel lokal
                mov [rbp-8], 10       ; int a = 10
                mov [rbp-16], 32      ; int b = 32
                mov rax, [rbp-8]
                add rax, [rbp-16]     ; rax = a + b
                leave
                ret
        """.trimIndent(),
    )

    private val samplesEn: List<Pair<String, String>> = listOf(
        "Sum 1..5 (loop)" to """
            ; compute 1 + 2 + 3 + 4 + 5
                xor rax, rax      ; total = 0
                mov rcx, 1        ; i = 1
            loop:
                add rax, rcx      ; total += i
                inc rcx           ; i++
                cmp rcx, 6
                jl loop           ; repeat while i < 6
                ret               ; result in rax
        """.trimIndent(),
        "Functions & stack frames" to """
            ; main calls square(7)
            main:
                mov rdi, 7        ; first argument (System V ABI)
                call square
                add rax, 1        ; result + 1
                ret
            square:
                push rbp          ; prologue
                mov rbp, rsp
                mov rax, rdi
                imul rax, rdi
                pop rbp           ; epilogue
                ret
        """.trimIndent(),
        "Password check (mini crackme)" to """
            ; rdi = user input, secret key = 1337 XOR 0x55
                mov rdi, 1337     ; try changing this number!
                xor rdi, 0x55
                cmp rdi, 1388
                jne fail
                mov rax, 1        ; access granted
                ret
            fail:
                xor rax, rax      ; access denied
                ret
        """.trimIndent(),
        "Local variables on the stack" to """
                push rbp
                mov rbp, rsp
                sub rsp, 16           ; room for 2 locals
                mov [rbp-8], 10       ; int a = 10
                mov [rbp-16], 32      ; int b = 32
                mov rax, [rbp-8]
                add rax, [rbp-16]     ; rax = a + b
                leave
                ret
        """.trimIndent(),
    )
}
