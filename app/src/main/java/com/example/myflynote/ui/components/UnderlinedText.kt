package com.example.myflynote.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.ui.theme.FlyNotePaywallAccent
import com.example.myflynote.ui.theme.FlyNotePaywallText
import com.example.myflynote.ui.theme.FlyNoteTheme

@Composable
internal fun UnderlinedText(
    text: String,
    modifier: Modifier = Modifier,
    underlinedText: String = text,
    textColor: Color = LocalContentColor.current,
    fontSize: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    fontWeight: FontWeight? = null,
    textAlign: TextAlign? = null,
    underlineColor: Color = FlyNotePaywallAccent,
    underlineWidth: Dp = 3.5.dp,
    underlineOffsetY: Dp = 1.dp
) {
    val startIndex = remember(text, underlinedText) {
        if (underlinedText.isEmpty()) -1 else text.indexOf(underlinedText)
    }
    val endIndex = if (startIndex >= 0) startIndex + underlinedText.length - 1 else -1
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    Text(
        text = text,
        color = textColor,
        fontSize = fontSize,
        lineHeight = lineHeight,
        fontWeight = fontWeight,
        textAlign = textAlign,
        onTextLayout = { textLayoutResult = it },
        modifier = modifier.drawBehind {
            val layout = textLayoutResult ?: return@drawBehind
            if (startIndex < 0 || endIndex < startIndex || endIndex >= text.length) {
                return@drawBehind
            }

            val startLine = layout.getLineForOffset(startIndex)
            val endLine = layout.getLineForOffset(endIndex)
            val strokePx = underlineWidth.toPx()
            val offsetYPx = underlineOffsetY.toPx()

            for (line in startLine..endLine) {
                val lineStartOffset =
                    if (line == startLine) startIndex else layout.getLineStart(line)
                val lineEndOffset = if (line == endLine) {
                    endIndex
                } else {
                    layout.getLineEnd(line, visibleEnd = true) - 1
                }
                if (lineEndOffset < lineStartOffset) continue

                val left = layout.getBoundingBox(lineStartOffset).left
                val right = layout.getBoundingBox(lineEndOffset).right
                val y = layout.getLineBottom(line) - offsetYPx

                drawLine(
                    color = underlineColor,
                    start = Offset(left, y),
                    end = Offset(right, y),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun UnderlinedTextPreview() {
    FlyNoteTheme {
        Surface {
            UnderlinedText(
                text = "không còn mất ghi chú.",
                underlinedText = "mất ghi chú.",
                textColor = FlyNotePaywallText,
                fontSize = 26.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(16.dp)
            )
        }
    }
}
