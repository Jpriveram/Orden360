package edu.ucb.project.auth.presentation

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit

internal val OrdenNavy = Color(0xFF0B192C)
internal val OrdenBlue = Color(0xFF1E3E62)
internal val OrdenGold = Color(0xFFD4AF37)
internal val OrdenBackground = Color(0xFFF8FAFC)
internal val OrdenSlate = Color(0xFF475569)

@Composable
internal fun OrdenWordmark(color: Color, size: TextUnit, weight: FontWeight) {
    Text(
        text = buildAnnotatedString {
            append("Orden")
            withStyle(SpanStyle(color = OrdenGold)) { append("360") }
        },
        color = color,
        fontSize = size,
        fontWeight = weight,
    )
}
