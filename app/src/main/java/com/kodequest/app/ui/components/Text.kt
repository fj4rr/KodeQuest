package com.kodequest.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kodequest.app.ui.theme.CodeStyle
import com.kodequest.app.ui.theme.KQ
import com.kodequest.app.ui.theme.Mono

/** Mengubah **tebal** dan `kode` menjadi AnnotatedString. */
fun inlineMarkup(text: String, codeColor: Color = KQ.Cyan): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end < 0) { append(text.substring(i)); i = text.length } else {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = KQ.Text)) { append(text.substring(i + 2, end)) }
                    i = end + 2
                }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end < 0) { append(text.substring(i)); i = text.length } else {
                    withStyle(SpanStyle(fontFamily = Mono, color = codeColor, background = KQ.CodeBg, fontSize = 0.92.em())) {
                        append(text.substring(i + 1, end))
                    }
                    i = end + 1
                }
            }
            else -> { append(text[i]); i++ }
        }
    }
}

private fun Double.em() = androidx.compose.ui.unit.TextUnit(this.toFloat(), androidx.compose.ui.unit.TextUnitType.Em)

@Composable
fun RichText(text: String, modifier: Modifier = Modifier, style: TextStyle = MaterialTheme.typography.bodyLarge, color: Color = KQ.Text.copy(alpha = 0.92f)) {
    val annotated = remember(text) { inlineMarkup(text) }
    Text(annotated, modifier = modifier, style = style, color = color)
}

private val keywords = mapOf(
    "c" to setOf("int", "char", "float", "double", "void", "return", "if", "else", "for", "while", "do", "switch", "case", "break", "continue", "default", "struct", "typedef", "unsigned", "signed", "long", "short", "const", "static", "sizeof", "NULL", "include", "define"),
    "python" to setOf("def", "return", "if", "elif", "else", "for", "while", "in", "import", "from", "as", "with", "try", "except", "finally", "raise", "class", "lambda", "True", "False", "None", "and", "or", "not", "is", "break", "continue", "pass", "yield"),
    "rust" to setOf("fn", "let", "mut", "if", "else", "loop", "while", "for", "in", "match", "return", "struct", "enum", "impl", "use", "pub", "mod", "self", "Self", "true", "false", "break", "continue", "unsafe", "trait", "where", "as", "ref", "move"),
    "asm" to setOf("mov", "add", "sub", "imul", "xor", "and", "or", "not", "neg", "cmp", "test", "jmp", "je", "jz", "jne", "jnz", "jl", "jle", "jg", "jge", "jb", "ja", "jae", "push", "pop", "call", "ret", "lea", "inc", "dec", "leave", "nop", "hlt", "shl", "shr"),
    "bash" to setOf("cd", "gcc", "cargo", "file", "strings", "objdump", "gdb", "checksec", "less", "python3", "sudo"),
    "yara" to setOf("rule", "meta", "strings", "condition", "and", "or", "all", "any", "of", "them", "ascii", "wide"),
)
private val types = setOf("String", "Vec", "Option", "Result", "Some", "None", "Ok", "Err", "i32", "u8", "u16", "u32", "usize", "f64", "bool", "str", "char", "int", "print", "printf", "println", "len", "range", "malloc", "free",
    "rax", "rbx", "rcx", "rdx", "rsi", "rdi", "rbp", "rsp", "rip", "eax", "ebx", "ecx", "edx", "edi", "esi", "r8", "r9")

private fun tokenRegex(lang: String): Regex {
    val comment = when (lang) {
        "c", "rust", "yara" -> "//.*"
        "python", "bash" -> "#.*"
        "asm" -> ";.*"
        else -> "(?!x)x"
    }
    return Regex("($comment)|(\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])')|(\\b0x[0-9A-Fa-f]+\\b|\\b\\d+(?:\\.\\d+)?\\b)|([A-Za-z_][A-Za-z0-9_]*)")
}

fun highlight(code: String, lang: String): AnnotatedString = buildAnnotatedString {
    val kw = keywords[lang] ?: emptySet()
    val regex = tokenRegex(lang)
    code.lines().forEachIndexed { idx, line ->
        if (idx > 0) append('\n')
        var last = 0
        for (m in regex.findAll(line)) {
            val (comment, str, num, word) = m.destructured
            val style: SpanStyle? = when {
                comment.isNotEmpty() -> SpanStyle(color = KQ.CodeComment)
                str.isNotEmpty() -> SpanStyle(color = KQ.CodeString)
                num.isNotEmpty() -> SpanStyle(color = KQ.CodeNumber)
                word in kw -> SpanStyle(color = KQ.CodeKeyword, fontWeight = FontWeight.SemiBold)
                word in types -> SpanStyle(color = KQ.CodeType)
                else -> null
            }
            if (style == null) continue
            append(line.substring(last, m.range.first))
            withStyle(style) { append(m.value) }
            last = m.range.last + 1
        }
        if (last < line.length) append(line.substring(last))
    }
}

private val langLabel = mapOf("c" to "C", "python" to "Python", "rust" to "Rust", "asm" to "x86-64", "bash" to "Terminal", "yara" to "YARA", "text" to "Teks")

@Composable
fun CodeBlock(code: String, lang: String, modifier: Modifier = Modifier, caption: String? = null) {
    val annotated = remember(code, lang) { highlight(code, lang) }
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(KQ.CodeBg)
            .border(1.dp, KQ.Outline, RoundedCornerShape(14.dp)),
    ) {
        Row(Modifier.fillMaxWidth().background(KQ.SurfaceHigh.copy(alpha = 0.6f)).padding(horizontal = 12.dp, vertical = 6.dp)) {
            TrafficLights()
            Text(
                caption ?: (langLabel[lang] ?: lang),
                modifier = Modifier.padding(start = 10.dp),
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = Mono),
                color = KQ.TextDim,
            )
        }
        Text(
            annotated,
            style = CodeStyle,
            modifier = Modifier.horizontalScroll(rememberScrollState()).padding(14.dp),
            softWrap = false,
        )
    }
}

@Composable
private fun TrafficLights() {
    Row {
        listOf(Color(0xFFFF5F57), Color(0xFFFEBC2E), Color(0xFF28C840)).forEach {
            androidx.compose.foundation.layout.Box(
                Modifier.padding(end = 5.dp, top = 4.dp).clip(RoundedCornerShape(50)).background(it).padding(4.dp),
            )
        }
    }
}

@Composable
fun SectionLabel(text: String, color: Color = KQ.TextDim, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold),
        color = color,
    )
}
