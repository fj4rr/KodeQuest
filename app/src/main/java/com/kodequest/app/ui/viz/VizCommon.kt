package com.kodequest.app.ui.viz

import com.kodequest.app.data.tr
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kodequest.app.data.VisualKind
import com.kodequest.app.ui.AppController
import com.kodequest.app.ui.components.RichText
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ

/** Titik masuk semua visualisasi. */
@Composable
fun VisualHost(kind: VisualKind, compact: Boolean, controller: AppController?) {
    when (kind) {
        VisualKind.POINTER -> PointerViz()
        VisualKind.PY_REFERENCES -> PyRefViz()
        VisualKind.RUST_OWNERSHIP -> RustOwnershipViz()
        VisualKind.X86_CPU -> X86Lab(compact)
        VisualKind.BINARY -> BinaryViz()
        VisualKind.STACK_OVERFLOW -> StackOverflowViz(compact)
    }
}

/** Daftar baris kode dengan baris aktif yang disorot. */
@Composable
fun CodeTrace(lines: List<String>, active: Int, modifier: Modifier = Modifier, activeColor: Color = KQ.Neon) {
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(KQ.CodeBg)
            .padding(vertical = 6.dp),
    ) {
        lines.forEachIndexed { i, line ->
            val bg by animateColorAsState(if (i == active) activeColor.copy(alpha = 0.18f) else Color.Transparent, tween(250), label = "line$i")
            val fg = when {
                i == active -> KQ.Text
                i < active -> KQ.TextDim
                else -> KQ.TextDim.copy(alpha = 0.55f)
            }
            Row(Modifier.fillMaxWidth().background(bg).padding(horizontal = 10.dp, vertical = 2.dp)) {
                Text(if (i == active) "▶" else " ", style = CodeStyle.copy(color = activeColor), modifier = Modifier.padding(end = 6.dp))
                Text(line, style = CodeStyle.copy(color = fg), softWrap = false)
            }
        }
    }
}

/** Tombol langkah mundur/maju/reset untuk animasi bertahap. */
@Composable
fun Stepper(step: Int, total: Int, onStep: (Int) -> Unit, color: Color = KQ.Neon) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val colors = IconButtonDefaults.filledIconButtonColors(containerColor = KQ.SurfaceHigh, contentColor = KQ.Text)
        FilledIconButton(onClick = { onStep(0) }, colors = colors) { Icon(Icons.Filled.Replay, tr("Ulang", "Restart")) }
        FilledIconButton(onClick = { onStep((step - 1).coerceAtLeast(0)) }, enabled = step > 0, colors = colors) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, tr("Mundur", "Back")) }
        Text(tr("Langkah", "Step") + " ${step + 1}/$total", style = MaterialTheme.typography.labelLarge, color = KQ.TextDim, modifier = Modifier.weight(1f))
        FilledIconButton(
            onClick = { onStep((step + 1).coerceAtMost(total - 1)) },
            enabled = step < total - 1,
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = color, contentColor = Color.Black),
        ) { Icon(Icons.AutoMirrored.Filled.NavigateNext, tr("Maju", "Forward")) }
    }
}

@Composable
fun Narration(text: String, color: Color = KQ.Cyan) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.08f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            .padding(12.dp),
    ) {
        RichText(text, style = MaterialTheme.typography.bodyMedium)
    }
}
