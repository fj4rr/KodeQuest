package com.kodequest.app.ui.viz

import com.kodequest.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ

// ---------------------------------------------------------------- Bit / byte / hex

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BinaryViz() {
    var value by remember { mutableIntStateOf(0x41) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            for (bit in 7 downTo 0) {
                val on = (value shr bit) and 1 == 1
                val bg by animateColorAsState(if (on) KQ.Neon else KQ.SurfaceHigh, tween(200), label = "bit$bit")
                val scale by animateFloatAsState(if (on) 1f else 0.92f, spring(dampingRatio = 0.4f), label = "bitScale$bit")
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.8f)
                            .scale(scale)
                            .clip(RoundedCornerShape(10.dp))
                            .background(bg)
                            .clickable { value = value xor (1 shl bit) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (on) "1" else "0", style = CodeStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black, color = if (on) KQ.Bg else KQ.TextDim))
                    }
                    Text("${1 shl bit}", style = MaterialTheme.typography.labelSmall, color = KQ.TextDim)
                }
            }
        }
        val signed = value.toByte().toInt()
        val ascii = if (value in 32..126) "'${value.toChar()}'" else "·"
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            InfoTile("Unsigned", "$value", Modifier.weight(1f))
            InfoTile("Signed", "$signed", Modifier.weight(1f))
            InfoTile("Hex", "0x%02X".format(value), Modifier.weight(1f))
            InfoTile("ASCII", ascii, Modifier.weight(1f))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OpChip("+1") { value = (value + 1) and 0xFF }
            OpChip("-1") { value = (value - 1) and 0xFF }
            OpChip("<< 1") { value = (value shl 1) and 0xFF }
            OpChip(">> 1") { value = value shr 1 }
            OpChip("NOT") { value = value.inv() and 0xFF }
            OpChip("XOR 0x55") { value = value xor 0x55 }
            OpChip("NEG (-x)") { value = (-value) and 0xFF }
            OpChip("0") { value = 0 }
        }
        Narration(
            tr("Ketuk bit untuk membaliknya. Perhatikan: `0xFF` = 255 unsigned tapi **-1** signed (two's complement). Coba `+1` saat nilai 255: hasilnya wrap ke 0, inilah integer overflow. XOR dua kali dengan kunci sama mengembalikan nilai asal.", "Tap a bit to flip it. Notice: `0xFF` = 255 unsigned but **-1** signed (two's complement). Try `+1` at 255: it wraps to 0, that's integer overflow. XOR twice with the same key gets you the original back."),
        )
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(12.dp)).background(KQ.Surface).border(1.dp, KQ.Outline, RoundedCornerShape(12.dp)).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = KQ.TextDim)
        Text(value, style = CodeStyle.copy(fontWeight = FontWeight.Bold, fontSize = 15.sp))
    }
}

@Composable
private fun OpChip(label: String, onClick: () -> Unit) {
    Text(
        label,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(KQ.SurfaceHigh).clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        style = CodeStyle.copy(fontWeight = FontWeight.Bold),
    )
}

// ---------------------------------------------------------------- Stack buffer overflow

private enum class Region(val label: String, val color: Color) {
    BUF("char buf[16]", KQ.Cyan),
    CANARY("stack canary", KQ.Gold),
    RBP("saved rbp", KQ.Purple),
    RET("return address", KQ.Red),
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StackOverflowViz(compact: Boolean) {
    var input by remember { mutableStateOf("AAAAAAAA") }
    var canary by remember { mutableStateOf(true) }
    var safeFgets by remember { mutableStateOf(false) }

    val layout = buildList {
        repeat(16) { add(Region.BUF) }
        if (canary) repeat(8) { add(Region.CANARY) }
        repeat(8) { add(Region.RBP) }
        repeat(8) { add(Region.RET) }
    }
    val canaryBytes = listOf(0x00, 0x8F, 0x3A, 0xC1, 0x5E, 0x77, 0x19, 0xD2)
    val original = buildList {
        repeat(16) { add(0x00) }
        if (canary) addAll(canaryBytes)
        addAll(listOf(0x30, 0xE4, 0xFF, 0xFF, 0xFF, 0x7F, 0x00, 0x00))   // saved rbp (little-endian)
        addAll(listOf(0x56, 0x11, 0x40, 0x00, 0x00, 0x00, 0x00, 0x00))   // ret = 0x401156
    }
    val raw = input.encodeToByteArray().map { it.toInt() and 0xFF } + 0x00   // strcpy juga menyalin '\0'
    val written = if (safeFgets) raw.take(15) + 0x00 else raw
    val bytes = original.toMutableList()
    written.forEachIndexed { i, b -> if (i < bytes.size) bytes[i] = b }
    val overwritten = written.size

    val canaryBroken = canary && (16 until 24).any { bytes[it] != original[it] }
    val retStart = layout.indexOfFirst { it == Region.RET }
    val retChanged = (retStart until retStart + 8).any { bytes[it] != original[it] }
    val newRet = (retStart + 7 downTo retStart).fold(0L) { acc, i -> (acc shl 8) or bytes[i].toLong() }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("void vuln(char *input) { char buf[16]; ${if (safeFgets) "snprintf(buf, sizeof buf, \"%s\", input);" else "strcpy(buf, input);"} }", style = CodeStyle.copy(fontSize = 12.sp, color = KQ.TextDim))
        OutlinedTextField(
            value = input,
            onValueChange = { input = it.take(48) },
            label = { Text(tr("Input penyerang (${input.length} byte)", "Attacker input (${input.length} bytes)")) },
            singleLine = true,
            textStyle = CodeStyle,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KQ.Red, cursorColor = KQ.Red, focusedLabelColor = KQ.Red),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(8, 16, 24, 32, 40).forEach { n -> OpChip("A×$n") { input = "A".repeat(n) } }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Stack canary", style = MaterialTheme.typography.bodyMedium, color = KQ.Text, modifier = Modifier.weight(1f))
            Switch(canary, { canary = it }, colors = SwitchDefaults.colors(checkedTrackColor = KQ.Gold))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("Pakai fungsi berbatas (snprintf)", "Use a bounded function (snprintf)"), style = MaterialTheme.typography.bodyMedium, color = KQ.Text, modifier = Modifier.weight(1f))
            Switch(safeFgets, { safeFgets = it }, colors = SwitchDefaults.colors(checkedTrackColor = KQ.Neon))
        }

        SectionLabel(tr("Stack frame vuln() · alamat rendah → tinggi", "Stack frame vuln() · low → high address"))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(KQ.CodeBg).padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            layout.chunked(8).forEachIndexed { row, regions ->
                val region = regions.first()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (region == Region.BUF) "buf+${row * 8}" else region.label,
                        style = CodeStyle.copy(fontSize = 11.sp, color = region.color),
                        modifier = Modifier.width(if (compact) 78.dp else 104.dp),
                        maxLines = 1,
                    )
                    for (col in 0 until 8) {
                        val i = row * 8 + col
                        val hit = i < overwritten
                        val danger = hit && region != Region.BUF
                        val bg by animateColorAsState(
                            when {
                                danger -> KQ.Danger
                                hit -> KQ.Cyan.copy(alpha = 0.45f)
                                else -> region.color.copy(alpha = 0.12f)
                            },
                            tween(250), label = "b$i",
                        )
                        Box(
                            Modifier.weight(1f).padding(1.dp).height(28.dp).clip(RoundedCornerShape(4.dp)).background(bg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("%02X".format(bytes[i]), style = CodeStyle.copy(fontSize = 10.sp, color = if (danger) Color.White else KQ.Text))
                        }
                    }
                }
            }
        }

        val (status, color) = when {
            canaryBroken -> tr("🛡️ Canary berubah → `*** stack smashing detected ***`. Program dihentikan sebelum `ret`, exploit gagal (tapi tetap crash = DoS).", "🛡️ Canary changed → `*** stack smashing detected ***`. The program is killed before `ret`, exploit fails (but it still crashes = DoS).") to KQ.Gold
            retChanged -> tr("💥 Return address tertimpa! Saat `ret`, CPU lompat ke **0x%X**. Dengan nilai pilihan penyerang, alur program bisa dibajak.", "💥 Return address overwritten! On `ret`, the CPU jumps to **0x%X**. With a value the attacker picks, they can hijack the program.").format(newRet) to KQ.Danger
            overwritten > 16 -> tr("⚠️ Saved RBP mulai tertimpa. Sedikit lagi mencapai return address.", "⚠️ Saved RBP is getting overwritten. Almost at the return address.") to KQ.Flame
            else -> tr("✅ Input muat di buffer (${overwritten} byte termasuk '\\0'). Aman.", "✅ Input fits in the buffer (${overwritten} bytes incl. '\\0'). Safe.") to KQ.Neon
        }
        Narration(status, color)
        if (!compact) {
            Spacer(Modifier.height(4.dp))
            Narration(
                tr("Mitigasi berlapis: fungsi berbatas, stack canary, NX (stack tidak bisa dieksekusi), ASLR (alamat acak), dan bahasa memory-safe seperti Rust. Byte pertama canary sengaja `00` agar fungsi string berhenti dan sulit membocorkannya.", "Layered mitigations: bounded functions, stack canaries, NX (non-executable stack), ASLR (random addresses), and memory-safe languages like Rust. The canary's first byte is `00` on purpose so string functions stop there and it's hard to leak."),
                KQ.Blue,
            )
        }
    }
}
