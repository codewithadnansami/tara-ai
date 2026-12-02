package com.adnan.tara.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.adnan.tara.ui.theme.AccentEmerald
import com.adnan.tara.ui.theme.ElectricBlue

@Composable
fun BadgeTag(
    text: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = ElectricBlue.copy(alpha = 0.2f),
    textColor: Color = ElectricBlue
) {
    Box(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun NewBadge(modifier: Modifier = Modifier) {
    BadgeTag(
        text = "NEW",
        modifier = modifier,
        backgroundColor = AccentEmerald.copy(alpha = 0.2f),
        textColor = AccentEmerald
    )
}
