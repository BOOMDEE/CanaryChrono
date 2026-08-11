package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MarkdownText(
    markdownText: String,
    modifier: Modifier = Modifier
) {
    if (markdownText.isBlank()) return

    val lines = markdownText.lines()
    var inCodeBlock = false
    val codeBlockLines = mutableListOf<String>()

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        var i = 0
        while (i < lines.size) {
            val line = lines[i]
            val trimmed = line.trim()

            // Code block delimiter ```
            if (trimmed.startsWith("```")) {
                if (inCodeBlock) {
                    CodeBlockView(codeBlockLines.joinToString("\n"))
                    codeBlockLines.clear()
                    inCodeBlock = false
                } else {
                    inCodeBlock = true
                }
                i++
                continue
            }

            if (inCodeBlock) {
                codeBlockLines.add(line)
                i++
                continue
            }

            // Horizontal rule
            if (trimmed == "---" || trimmed == "***" || trimmed == "___") {
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                )
                i++
                continue
            }

            when {
                // Headings
                trimmed.startsWith("# ") -> {
                    Text(
                        text = parseFormattedString(trimmed.removePrefix("# ")),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(top = 2.dp, bottom = 1.dp)
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = parseFormattedString(trimmed.removePrefix("## ")),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(top = 2.dp, bottom = 1.dp)
                    )
                }
                trimmed.startsWith("### ") || trimmed.startsWith("#### ") -> {
                    Text(
                        text = parseFormattedString(trimmed.removePrefix("### ").removePrefix("#### ")),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                // Blockquotes
                trimmed.startsWith("> ") -> {
                    QuoteBlockView(text = parseFormattedString(trimmed.removePrefix("> ")))
                }

                // Checkbox items (- [ ] / - [x])
                trimmed.startsWith("- [ ] ") || trimmed.startsWith("* [ ] ") -> {
                    CheckboxItemView(checked = false, text = parseFormattedString(trimmed.substring(6)))
                }
                trimmed.startsWith("- [x] ") || trimmed.startsWith("- [X] ") ||
                trimmed.startsWith("* [x] ") || trimmed.startsWith("* [X] ") -> {
                    CheckboxItemView(checked = true, text = parseFormattedString(trimmed.substring(6)))
                }

                // Unordered lists (- or * or +)
                trimmed.startsWith("- ") || trimmed.startsWith("* ") || trimmed.startsWith("+ ") -> {
                    Row(
                        modifier = Modifier.padding(start = 4.dp, top = 1.dp, bottom = 1.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "• ",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = parseFormattedString(trimmed.substring(2)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Ordered lists (e.g. "1. ")
                trimmed.matches(Regex("^\\d+\\.\\s.*")) -> {
                    val dotIdx = trimmed.indexOf(". ")
                    val num = trimmed.substring(0, dotIdx + 1)
                    val content = trimmed.substring(dotIdx + 2)
                    Row(
                        modifier = Modifier.padding(start = 4.dp, top = 1.dp, bottom = 1.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "$num ",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = parseFormattedString(content),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Empty line
                trimmed.isEmpty() -> {
                    Spacer(modifier = Modifier.height(2.dp))
                }

                // Normal paragraph text
                else -> {
                    Text(
                        text = parseFormattedString(trimmed),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            i++
        }

        if (inCodeBlock && codeBlockLines.isNotEmpty()) {
            CodeBlockView(codeBlockLines.joinToString("\n"))
        }
    }
}

@Composable
private fun CodeBlockView(codeText: String) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .horizontalScroll(rememberScrollState())
                .padding(8.dp)
        ) {
            Text(
                text = codeText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun QuoteBlockView(text: AnnotatedString) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@Composable
private fun CheckboxItemView(checked: Boolean, text: AnnotatedString) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
            contentDescription = if (checked) "Checked" else "Unchecked",
            tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(end = 4.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall.copy(
                textDecoration = if (checked) TextDecoration.LineThrough else TextDecoration.None
            ),
            color = if (checked) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
    }
}

private fun parseFormattedString(input: String): AnnotatedString {
    return buildAnnotatedString {
        var cursor = 0
        val length = input.length

        while (cursor < length) {
            val bold1 = input.indexOf("**", cursor)
            val bold2 = input.indexOf("__", cursor)
            val strike = input.indexOf("~~", cursor)
            val code = input.indexOf("`", cursor)
            val link = input.indexOf("[", cursor)

            var italic1 = input.indexOf("*", cursor)
            if (italic1 != -1 && italic1 == bold1) {
                italic1 = input.indexOf("*", italic1 + 2)
            }
            var italic2 = input.indexOf("_", cursor)
            if (italic2 != -1 && italic2 == bold2) {
                italic2 = input.indexOf("_", italic2 + 2)
            }

            val map = mutableListOf<Pair<Int, String>>()
            if (bold1 != -1) map.add(bold1 to "bold1")
            if (bold2 != -1) map.add(bold2 to "bold2")
            if (italic1 != -1) map.add(italic1 to "italic1")
            if (italic2 != -1) map.add(italic2 to "italic2")
            if (strike != -1) map.add(strike to "strike")
            if (code != -1) map.add(code to "code")
            if (link != -1) map.add(link to "link")

            map.sortBy { it.first }

            if (map.isEmpty()) {
                append(input.substring(cursor))
                break
            }

            val (earliest, type) = map.first()

            if (earliest > cursor) {
                append(input.substring(cursor, earliest))
            }

            when (type) {
                "bold1" -> {
                    val end = input.indexOf("**", earliest + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(input.substring(earliest + 2, end))
                        }
                        cursor = end + 2
                    } else {
                        append("**")
                        cursor = earliest + 2
                    }
                }
                "bold2" -> {
                    val end = input.indexOf("__", earliest + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(input.substring(earliest + 2, end))
                        }
                        cursor = end + 2
                    } else {
                        append("__")
                        cursor = earliest + 2
                    }
                }
                "italic1" -> {
                    val end = input.indexOf("*", earliest + 1)
                    if (end != -1 && end != input.indexOf("**", earliest)) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(input.substring(earliest + 1, end))
                        }
                        cursor = end + 1
                    } else {
                        append("*")
                        cursor = earliest + 1
                    }
                }
                "italic2" -> {
                    val end = input.indexOf("_", earliest + 1)
                    if (end != -1 && end != input.indexOf("__", earliest)) {
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(input.substring(earliest + 1, end))
                        }
                        cursor = end + 1
                    } else {
                        append("_")
                        cursor = earliest + 1
                    }
                }
                "strike" -> {
                    val end = input.indexOf("~~", earliest + 2)
                    if (end != -1) {
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                            append(input.substring(earliest + 2, end))
                        }
                        cursor = end + 2
                    } else {
                        append("~~")
                        cursor = earliest + 2
                    }
                }
                "code" -> {
                    val end = input.indexOf("`", earliest + 1)
                    if (end != -1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 12.sp,
                                background = Color.Gray.copy(alpha = 0.15f)
                            )
                        ) {
                            append(input.substring(earliest + 1, end))
                        }
                        cursor = end + 1
                    } else {
                        append("`")
                        cursor = earliest + 1
                    }
                }
                "link" -> {
                    val closeBracket = input.indexOf("]", earliest + 1)
                    val openParen = if (closeBracket != -1 && closeBracket + 1 < length && input[closeBracket + 1] == '(') closeBracket + 1 else -1
                    val closeParen = if (openParen != -1) input.indexOf(")", openParen + 1) else -1

                    if (closeBracket != -1 && openParen != -1 && closeParen != -1) {
                        val linkText = input.substring(earliest + 1, closeBracket)
                        withStyle(
                            SpanStyle(
                                color = Color(0xFF2196F3),
                                textDecoration = TextDecoration.Underline
                            )
                        ) {
                            append(linkText)
                        }
                        cursor = closeParen + 1
                    } else {
                        append("[")
                        cursor = earliest + 1
                    }
                }
                else -> {
                    cursor = earliest + 1
                }
            }
        }
    }
}
