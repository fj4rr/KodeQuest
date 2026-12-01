package com.kodequest.app.ui.viz

import com.kodequest.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private val CELL_H = 52.dp
private val CELL_GAP = 10.dp

/** Gambar panah dengan kepala segitiga. */
private fun DrawScope.arrow(from: Offset, to: Offset, color: Color, bulge: Float, dashed: Boolean = false, alpha: Float = 1f) {
    val ctrl = Offset((from.x + to.x) / 2 + bulge, (from.y + to.y) / 2)
    val path = Path().apply { moveTo(from.x, from.y); quadraticTo(ctrl.x, ctrl.y, to.x, to.y) }
    drawPath(
        path, color.copy(alpha = alpha),
        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(12f, 10f)) else null),
    )
    val angle = atan2(to.y - ctrl.y, to.x - ctrl.x)
    val len = 12.dp.toPx()
    val head = Path().apply {
        moveTo(to.x, to.y)
        lineTo(to.x - len * cos(angle - 0.45f), to.y - len * sin(angle - 0.45f))
        lineTo(to.x - len * cos(angle + 0.45f), to.y - len * sin(angle + 0.45f))
        close()
    }
    drawPath(head, color.copy(alpha = alpha))
}

@Composable
private fun MemCell(
    address: String,
    name: String,
    value: String,
    highlight: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false,
    strike: Boolean = false,
) {
    val border by animateColorAsState(if (highlight) color else KQ.Outline, tween(300), label = "cellBorder")
    val pop by animateFloatAsState(if (highlight) 1.04f else 1f, spring(dampingRatio = 0.4f), label = "cellPop")
    Row(
        modifier
            .height(CELL_H)
            .scale(pop)
            .alpha(if (dimmed) 0.4f else 1f)
            .clip(RoundedCornerShape(12.dp))
            .background(if (highlight) color.copy(alpha = 0.14f) else KQ.SurfaceHigh)
            .border(2.dp, border, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (address.isNotEmpty()) {
            Text(address, style = CodeStyle.copy(color = KQ.TextDim), modifier = Modifier.width(64.dp))
        }
        Text(name, style = CodeStyle.copy(color = color, fontWeight = FontWeight.Bold, textDecoration = if (strike) TextDecoration.LineThrough else null), modifier = Modifier.weight(1f))
        Text(value, style = CodeStyle.copy(color = KQ.Text, fontWeight = FontWeight.Bold))
    }
}

private fun rowY(index: Int): Dp = (CELL_H + CELL_GAP) * index + CELL_H / 2

// ---------------------------------------------------------------- C pointer

private data class PtrStep(val line: Int, val a: String, val b: String, val p: String, val target: Int?, val hi: Set<String>, val say: String)

@Composable
fun PointerViz() {
    val code = listOf("int a = 10;", "int b = 20;", "int *p = &a;", "*p = 42;", "p = &b;", "*p += 1;", "printf(\"%d %d\", a, b);")
    val steps = listOf(
        PtrStep(0, "10", "?", "?", null, setOf("a"), tr("Variabel `a` mendapat kotak 4 byte di alamat **0x1000** berisi 10.", "Variable `a` gets a 4-byte box at address **0x1000** holding 10.")),
        PtrStep(1, "10", "20", "?", null, setOf("b"), tr("`b` ada di alamat berikutnya, **0x1004** (int = 4 byte).", "`b` sits at the next address, **0x1004** (int = 4 bytes).")),
        PtrStep(2, "10", "20", "0x1000", 0, setOf("p"), tr("`p` menyimpan **alamat** a (`&a` = 0x1000). Panah = \"menunjuk ke\".", "`p` stores the **address** of a (`&a` = 0x1000). Arrow = \"points to\".")),
        PtrStep(3, "42", "20", "0x1000", 0, setOf("a"), tr("`*p = 42` menulis ke alamat yang ditunjuk p, jadi **a berubah** jadi 42 tanpa menyebut nama a.", "`*p = 42` writes to wherever p points, so **a changes** to 42 without ever naming a.")),
        PtrStep(4, "42", "20", "0x1004", 1, setOf("p"), tr("Isi p diganti alamat b. Panah berpindah, a tidak terpengaruh.", "p now holds b's address. The arrow moves, a is untouched.")),
        PtrStep(5, "42", "21", "0x1004", 1, setOf("b"), tr("`*p += 1` menambah nilai di 0x1004 → b = 21.", "`*p += 1` bumps the value at 0x1004 → b = 21.")),
        PtrStep(6, "42", "21", "0x1004", 1, emptySet(), tr("Output: **42 21**. Pointer = cara mengakses memori secara tidak langsung.", "Output: **42 21**. Pointers = accessing memory indirectly.")),
    )
    var step by remember { mutableIntStateOf(0) }
    val s = steps[step]
    val color = Color(0xFF5C9DFF)
    val targetY by animateFloatAsState((s.target ?: 0).toFloat(), spring(dampingRatio = 0.55f, stiffness = 120f), label = "ptr")
    val arrowAlpha by animateFloatAsState(if (s.target != null) 1f else 0f, tween(300), label = "ptrAlpha")

    Column {
        CodeTrace(code, s.line, activeColor = color)
        Spacer(Modifier.height(12.dp))
        SectionLabel(tr("Memori (stack)", "Memory (stack)"))
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height((CELL_H + CELL_GAP) * 3)) {
            Column(Modifier.fillMaxWidth().padding(end = 56.dp), verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                MemCell("0x1000", "int a", s.a, "a" in s.hi, color, Modifier.fillMaxWidth())
                MemCell("0x1004", "int b", s.b, "b" in s.hi, color, Modifier.fillMaxWidth())
                MemCell("0x1008", "int *p", s.p, "p" in s.hi, KQ.Gold, Modifier.fillMaxWidth())
            }
            Canvas(Modifier.fillMaxSize()) {
                if (arrowAlpha <= 0f) return@Canvas
                val x = size.width - 56.dp.toPx()
                val from = Offset(x, rowY(2).toPx())
                val to = Offset(x + 2.dp.toPx(), (CELL_H + CELL_GAP).toPx() * targetY + (CELL_H / 2).toPx())
                arrow(from, to, KQ.Gold, bulge = 90.dp.toPx(), alpha = arrowAlpha)
            }
        }
        Narration(s.say)
        Stepper(step, steps.size, { step = it }, color)
    }
}

// ---------------------------------------------------------------- Python references

private data class PyStep(val line: Int, val obj1: List<Int>?, val obj2: List<Int>?, val names: Map<String, Int>, val hi: Set<String>, val say: String)

@Composable
fun PyRefViz() {
    val code = listOf("a = [1, 2, 3]", "b = a", "b.append(4)", "c = a.copy()", "c.append(5)", "print(a is b, a is c)")
    val steps = listOf(
        PyStep(0, listOf(1, 2, 3), null, mapOf("a" to 1), setOf("obj1", "a"), tr("Python membuat objek list di memori, lalu menempelkan **nama** `a` padanya.", "Python creates a list object in memory, then sticks the **name** `a` on it.")),
        PyStep(1, listOf(1, 2, 3), null, mapOf("a" to 1, "b" to 1), setOf("b"), tr("`b = a` **tidak menyalin**. Sekarang dua nama menunjuk objek yang sama (aliasing).", "`b = a` **does not copy**. Now two names point at the same object (aliasing).")),
        PyStep(2, listOf(1, 2, 3, 4), null, mapOf("a" to 1, "b" to 1), setOf("obj1"), tr("Mengubah lewat `b` juga terlihat dari `a`, karena objeknya satu!", "Changing it through `b` shows up in `a` too, it's the same object!")),
        PyStep(3, listOf(1, 2, 3, 4), listOf(1, 2, 3, 4), mapOf("a" to 1, "b" to 1, "c" to 2), setOf("obj2", "c"), tr("`copy()` membuat **objek baru** dengan isi sama. `c` menunjuk objek berbeda.", "`copy()` makes a **new object** with the same contents. `c` points somewhere else.")),
        PyStep(4, listOf(1, 2, 3, 4), listOf(1, 2, 3, 4, 5), mapOf("a" to 1, "b" to 1, "c" to 2), setOf("obj2"), tr("Mengubah `c` tidak memengaruhi `a`/`b`.", "Changing `c` doesn't touch `a`/`b`.")),
        PyStep(5, listOf(1, 2, 3, 4), listOf(1, 2, 3, 4, 5), mapOf("a" to 1, "b" to 1, "c" to 2), emptySet(), tr("Output: **True False**. `is` membandingkan identitas objek, `==` membandingkan isi.", "Output: **True False**. `is` compares identity, `==` compares contents.")),
    )
    var step by remember { mutableIntStateOf(0) }
    val s = steps[step]
    val color = Color(0xFFFFD43B)
    val nameRows = listOf("a", "b", "c")
    val objRow = mapOf(1 to 0, 2 to 2)

    Column {
        CodeTrace(code, s.line, activeColor = color)
        Spacer(Modifier.height(12.dp))
        Row {
            SectionLabel(tr("Nama", "Names"), modifier = Modifier.weight(0.35f))
            SectionLabel(tr("Objek (heap)", "Objects (heap)"), modifier = Modifier.weight(0.65f))
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height((CELL_H + CELL_GAP) * 3)) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(0.3f), verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                    nameRows.forEach { n ->
                        val present = n in s.names
                        MemCell("", n, "", n in s.hi, color, Modifier.fillMaxWidth().alpha(if (present) 1f else 0f))
                    }
                }
                Spacer(Modifier.weight(0.1f))
                Column(Modifier.weight(0.6f), verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                    for (row in 0..2) {
                        val obj = when (row) { 0 -> s.obj1; 2 -> s.obj2; else -> null }
                        val id = if (row == 0) "obj1" else "obj2"
                        MemCell("", "list", obj?.joinToString(", ", "[", "]") ?: "", id in s.hi, KQ.Cyan, Modifier.fillMaxWidth().alpha(if (obj != null) 1f else 0f))
                    }
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                val startX = size.width * 0.3f
                val endX = size.width * 0.4f
                s.names.forEach { (n, obj) ->
                    val from = Offset(startX, rowY(nameRows.indexOf(n)).toPx())
                    val to = Offset(endX - 2.dp.toPx(), rowY(objRow.getValue(obj)).toPx())
                    arrow(from, to, color, bulge = 0f)
                }
            }
        }
        Narration(s.say)
        Stepper(step, steps.size, { step = it }, color)
    }
}

// ---------------------------------------------------------------- Rust ownership

private data class RsStep(
    val line: Int,
    val s1: String?, val s1Moved: Boolean,
    val s2: String?, val r: String?,
    val heap: Boolean,
    val hi: Set<String>, val say: String, val error: Boolean = false,
)

@Composable
fun RustOwnershipViz() {
    val code = listOf("{", "    let s1 = String::from(\"halo\");", "    let s2 = s1;", "    println!(\"{s1}\");", "    let r = &s2;", "    println!(\"{r}\");", "}")
    val steps = listOf(
        RsStep(1, "ptr·len 4·cap 4", false, null, null, true, setOf("s1", "heap"), tr("`s1` di stack berisi pointer, panjang, kapasitas. Teks \"halo\" ada di **heap**. s1 adalah **owner**.", "`s1` on the stack holds a pointer, length, capacity. The text \"halo\" lives on the **heap**. s1 is the **owner**.")),
        RsStep(2, "ptr·len 4·cap 4", true, "ptr·len 4·cap 4", null, true, setOf("s2"), tr("**Move**: ownership pindah ke `s2`. Data heap tidak disalin, `s1` dinyatakan tidak valid.", "**Move**: ownership goes to `s2`. Heap data isn't copied, `s1` becomes invalid.")),
        RsStep(3, "ptr·len 4·cap 4", true, "ptr·len 4·cap 4", null, true, setOf("s1"), tr("❌ **error[E0382]: borrow of moved value: `s1`**. Compiler menolak, mencegah use-after-free.", "❌ **error[E0382]: borrow of moved value: `s1`**. The compiler says no, preventing a use-after-free."), error = true),
        RsStep(4, "ptr·len 4·cap 4", true, "ptr·len 4·cap 4", "&s2", true, setOf("r"), tr("`r = &s2` **meminjam** (borrow) tanpa mengambil ownership. Garis putus-putus = referensi.", "`r = &s2` **borrows** without taking ownership. Dashed line = reference.")),
        RsStep(5, "ptr·len 4·cap 4", true, "ptr·len 4·cap 4", "&s2", true, setOf("r"), tr("Membaca lewat referensi aman: s2 masih owner dan masih hidup.", "Reading through the reference is safe: s2 is still the owner and still alive.")),
        RsStep(6, null, true, null, null, false, setOf("heap"), tr("Akhir scope: `r` berakhir, lalu `s2` di-**drop** → heap dibebaskan tepat **sekali**. Tidak ada double free, tanpa garbage collector.", "End of scope: `r` ends, then `s2` gets **dropped** → heap freed exactly **once**. No double free, no garbage collector.")),
    )
    var step by remember { mutableIntStateOf(0) }
    val s = steps[step]
    val color = Color(0xFFFF7A45)
    val heapAlpha by animateFloatAsState(if (s.heap) 1f else 0f, tween(600), label = "heap")

    Column {
        CodeTrace(code, s.line, activeColor = if (s.error) KQ.Danger else color)
        Spacer(Modifier.height(12.dp))
        Row {
            SectionLabel("Stack", modifier = Modifier.weight(0.55f))
            SectionLabel("Heap", modifier = Modifier.weight(0.45f))
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height((CELL_H + CELL_GAP) * 3)) {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(0.55f), verticalArrangement = Arrangement.spacedBy(CELL_GAP)) {
                    MemCell("", "s1", if (s.s1Moved && s.s1 != null) "moved" else s.s1 ?: "", "s1" in s.hi, if (s.error) KQ.Danger else color, Modifier.fillMaxWidth().alpha(if (s.s1 != null) 1f else 0.15f), dimmed = s.s1Moved && !s.error, strike = s.s1Moved)
                    MemCell("", "s2", s.s2 ?: "", "s2" in s.hi, color, Modifier.fillMaxWidth().alpha(if (s.s2 != null) 1f else 0.15f))
                    MemCell("", "r", s.r ?: "", "r" in s.hi, KQ.Cyan, Modifier.fillMaxWidth().alpha(if (s.r != null) 1f else 0.15f))
                }
                Spacer(Modifier.weight(0.12f))
                Column(Modifier.weight(0.33f)) {
                    Box(Modifier.offset(y = CELL_H / 2 + CELL_GAP / 2).alpha(heapAlpha)) {
                        MemCell("", "", "\"halo\"", "heap" in s.hi, KQ.Gold, Modifier.fillMaxWidth())
                    }
                }
            }
            Canvas(Modifier.fillMaxSize()) {
                val stackRight = size.width * 0.55f
                val heapLeft = size.width * 0.67f
                val heapY = (CELL_H + CELL_GAP / 2).toPx()
                if (s.s1 != null && !s.s1Moved) arrow(Offset(stackRight, rowY(0).toPx()), Offset(heapLeft, heapY), color, 0f)
                if (s.s2 != null) arrow(Offset(stackRight, rowY(1).toPx()), Offset(heapLeft, heapY), color, 0f)
                if (s.r != null) {
                    val x = 8.dp.toPx()
                    arrow(Offset(x, rowY(2).toPx()), Offset(x, rowY(1).toPx() + 14.dp.toPx()), KQ.Cyan, bulge = -40.dp.toPx(), dashed = true)
                }
            }
        }
        Narration(s.say, if (s.error) KQ.Danger else KQ.Cyan)
        Stepper(step, steps.size, { step = it }, color)
        Text(tr("Tip: Lihat bagaimana compiler mencegah bug yang di C hanya terdeteksi saat runtime.", "Tip: see how the compiler blocks bugs that C would only catch at runtime."), style = MaterialTheme.typography.bodySmall.copy(fontFamily = Mono), color = KQ.TextDim, modifier = Modifier.padding(top = 6.dp))
    }
}
