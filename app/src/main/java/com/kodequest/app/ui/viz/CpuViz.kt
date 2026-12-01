package com.kodequest.app.ui.viz

import com.kodequest.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.ui.components.SectionLabel
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.viz.X86
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun X86Lab(compact: Boolean) {
    var sampleIdx by remember { mutableIntStateOf(0) }
    var source by remember { mutableStateOf(X86.samples[0].second) }
    val parsed = remember(source) { runCatching { X86.parse(source) } }
    var state by remember(source) { mutableStateOf(X86.initialState()) }
    var running by remember(source) { mutableStateOf(false) }
    val program = parsed.getOrNull()

    LaunchedEffect(running, program) {
        while (running && program != null && !state.halted) {
            state = X86.step(program, state)
            delay(450)
        }
        running = false
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            X86.samples.forEachIndexed { i, (name, code) ->
                val sel = i == sampleIdx
                Text(
                    name,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (sel) KQ.Neon else KQ.SurfaceHigh)
                        .clickable { sampleIdx = i; source = code }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (sel) KQ.Bg else KQ.Text,
                )
            }
        }

        if (!compact) {
            OutlinedTextField(
                value = source,
                onValueChange = { source = it },
                label = { Text(tr("Editor assembly (sintaks Intel)", "Assembly editor (Intel syntax)")) },
                textStyle = CodeStyle.copy(fontSize = 12.sp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 160.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = KQ.Neon, cursorColor = KQ.Neon, focusedLabelColor = KQ.Neon),
            )
        }

        parsed.exceptionOrNull()?.let { e ->
            Text("⚠️ ${e.message}", color = KQ.Danger, style = MaterialTheme.typography.bodySmall)
        }

        if (program != null) {
            val activeLine = program.instrs.getOrNull(state.ip)?.line ?: -1
            CodeTrace(source.lines(), activeLine)

            // Register
            SectionLabel("Register")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp), maxItemsInEachRow = 3) {
                X86.REGISTERS.forEach { r ->
                    RegisterBox(r, state.reg(r), r in state.changed, Modifier.weight(1f))
                }
                RegisterBox("rip", state.ip.toLong(), true, Modifier.weight(1f), label = "#")
                Spacer(Modifier.weight(1f))
            }

            // Flags
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ZF" to state.flags.zf, "SF" to state.flags.sf, "CF" to state.flags.cf, "OF" to state.flags.of).forEach { (n, on) ->
                    val bg by animateColorAsState(if (on) KQ.Gold else KQ.SurfaceHigh, tween(250), label = n)
                    Text(
                        "$n=${if (on) 1 else 0}",
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp),
                        style = CodeStyle.copy(color = if (on) KQ.Bg else KQ.TextDim, fontWeight = FontWeight.Bold),
                    )
                }
            }

            // Stack
            val rsp = state.reg("rsp")
            val stackEntries = state.memory.keys.filter { it >= rsp - 8 && it < X86.STACK_TOP }.sortedDescending()
            SectionLabel(tr("Stack (alamat tinggi → rendah)", "Stack (high → low address)"))
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(KQ.CodeBg).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (stackEntries.isEmpty()) Text(tr("(kosong)", "(empty)"), style = CodeStyle.copy(color = KQ.TextDim))
                stackEntries.forEach { addr ->
                    val isTop = addr == rsp
                    val changed = "mem:$addr" in state.changed
                    val bg by animateColorAsState(if (changed) KQ.Neon.copy(alpha = 0.25f) else Color.Transparent, tween(300), label = "st$addr")
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(bg).padding(horizontal = 6.dp, vertical = 2.dp)) {
                        Text(X86.hex(addr), style = CodeStyle.copy(color = KQ.TextDim, fontSize = 12.sp), modifier = Modifier.width(110.dp))
                        Text(X86.fmt(state.memory[addr] ?: 0), style = CodeStyle.copy(fontSize = 12.sp), modifier = Modifier.weight(1f))
                        if (isTop) Text("← rsp", style = CodeStyle.copy(color = KQ.Gold, fontSize = 12.sp))
                        if (addr == state.reg("rbp") && !isTop) Text("← rbp", style = CodeStyle.copy(color = KQ.Cyan, fontSize = 12.sp))
                    }
                }
            }

            Narration(state.error ?: state.message, if (state.error != null) KQ.Danger else if (state.halted) KQ.Neon else KQ.Cyan)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                Button(
                    onClick = { state = X86.step(program, state) },
                    enabled = !state.halted && !running,
                    colors = ButtonDefaults.buttonColors(containerColor = KQ.Neon, contentColor = KQ.Bg),
                ) { Text("Step ▶", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = { running = !running }, enabled = !state.halted) { Text(if (running) "Pause ⏸" else "Run ⏩") }
                OutlinedButton(onClick = { running = false; state = X86.initialState() }) { Text("Reset ⟲") }
            }
            Text(tr("Langkah: ", "Steps: ") + state.steps, style = MaterialTheme.typography.labelSmall, color = KQ.TextDim)
        }
    }
}

@Composable
private fun RegisterBox(name: String, value: Long, changed: Boolean, modifier: Modifier, label: String = "") {
    val bg by animateColorAsState(if (changed) KQ.Neon.copy(alpha = 0.22f) else KQ.SurfaceHigh, tween(300), label = "reg$name")
    val border by animateColorAsState(if (changed) KQ.Neon else Color.Transparent, tween(300), label = "regB$name")
    Column(
        modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        Text(name.uppercase(), style = MaterialTheme.typography.labelSmall, color = KQ.Cyan)
        Box(Modifier.height(20.dp), contentAlignment = Alignment.CenterStart) {
            Text("$label${X86.fmt(value)}", style = CodeStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), maxLines = 1)
        }
    }
}
