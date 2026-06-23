package com.findsmth.ui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val PaperColor = Color(0xFFE6E2D6)
private val PaperShadow = Color(0xFF8A8A7A)
private val InkColor = Color(0xFF1C1C24)

@Composable
fun AiNoteSticker(
    note: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    if (note.isBlank()) return

    val rotation = if (compact) -4f else -3f

    Box(
        modifier = modifier
            .rotate(rotation)
            .shadow(
                elevation = if (compact) 4.dp else 6.dp,
                shape = RoundedCornerShape(if (compact) 4.dp else 6.dp),
                ambientColor = PaperShadow.copy(alpha = 0.4f),
                spotColor = PaperShadow.copy(alpha = 0.5f)
            )
            .clip(RoundedCornerShape(if (compact) 4.dp else 6.dp))
            .background(PaperColor)
            .border(0.5.dp, Color(0xFFB8B4A8), RoundedCornerShape(if (compact) 4.dp else 6.dp))
            .padding(
                horizontal = if (compact) 6.dp else 10.dp,
                vertical = if (compact) 4.dp else 7.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = note,
            style = if (compact) {
                MaterialTheme.typography.labelSmall
            } else {
                MaterialTheme.typography.bodySmall
            },
            color = InkColor,
            fontWeight = FontWeight.Medium,
            fontStyle = FontStyle.Italic,
            fontSize = if (compact) 9.sp else 12.sp,
            lineHeight = if (compact) 11.sp else 15.sp,
            maxLines = if (compact) 2 else 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}
