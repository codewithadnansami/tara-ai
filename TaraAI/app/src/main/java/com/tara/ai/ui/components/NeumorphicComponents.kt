package com.tara.ai.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Modifier.neumorphic(
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    isPressed: Boolean = false,
    elevation: Dp = 6.dp
): Modifier {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val lightShadow = if (isDark) Color(0xFF293245) else Color.White
    val darkShadow = if (isDark) Color(0xFF10141D) else Color(0xFFC5CCD8)

    return this.drawBehind {
        val cornerRadius = shape.topStart.toPx(size, this)
        drawIntoCanvas { canvas ->
            val paint = Paint().asFrameworkPaint()
            if (!isPressed) {
                // Top-left light shadow
                paint.color = lightShadow.toArgb()
                paint.isAntiAlias = true
                paint.setShadowLayer(elevation.toPx(), -elevation.toPx() / 2, -elevation.toPx() / 2, lightShadow.toArgb())
                canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint)

                // Bottom-right dark shadow
                paint.color = darkShadow.toArgb()
                paint.setShadowLayer(elevation.toPx(), elevation.toPx() / 2, elevation.toPx() / 2, darkShadow.toArgb())
                canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint)
            } else {
                // Pressed shadow
                paint.color = darkShadow.toArgb()
                paint.isAntiAlias = true
                paint.setShadowLayer(4.dp.toPx(), 2.dp.toPx(), 2.dp.toPx(), darkShadow.toArgb())
                canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, cornerRadius, cornerRadius, paint)
            }
        }
    }.background(MaterialTheme.colorScheme.background, shape)
}

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(16.dp),
    elevation: Dp = 6.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressedState by interactionSource.collectIsPressedAsState()

    val baseModifier = modifier
        .neumorphic(shape = shape, isPressed = pressedState, elevation = elevation)
        .clip(shape)

    val finalModifier = if (onClick != null) {
        baseModifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else {
        baseModifier
    }

    Surface(
        modifier = finalModifier,
        color = MaterialTheme.colorScheme.background,
        shape = shape
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun NeumorphicButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .neumorphic(shape = shape, isPressed = isPressed, elevation = 4.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun NeumorphicIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(12.dp),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = modifier
            .size(48.dp)
            .neumorphic(shape = shape, isPressed = isPressed, elevation = 4.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
fun NeumorphicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .drawBehind {
                val darkShadowColor = if (isDark) Color(0xFF10141D) else Color(0xFFC5CCD8)
                val paint = Paint().asFrameworkPaint()
                paint.color = darkShadowColor.toArgb()
                paint.isAntiAlias = true
                paint.setShadowLayer(3.dp.toPx(), 2.dp.toPx(), 2.dp.toPx(), darkShadowColor.toArgb())
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawRoundRect(0f, 0f, size.width, size.height, 12.dp.toPx(), 12.dp.toPx(), paint)
                }
            }
            .background(MaterialTheme.colorScheme.background, RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(12.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    textStyle = TextStyle(
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 14.sp
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun NeumorphicChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val shape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .neumorphic(shape = shape, isPressed = isPressed || selected, elevation = if (selected) 2.dp else 5.dp)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .background(
                color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.background
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
            fontSize = 13.sp
        )
    }
}

@Composable
fun NeumorphicSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(52.dp)
            .height(28.dp)
            .neumorphic(shape = CircleShape, isPressed = true, elevation = 2.dp)
            .clip(CircleShape)
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .neumorphic(shape = CircleShape, isPressed = false, elevation = 3.dp)
        )
    }
}

@Composable
fun NeumorphicProgressIndicator(
    progress: Float,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .neumorphic(shape = RoundedCornerShape(6.dp), isPressed = true, elevation = 3.dp)
            .clip(RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .background(MaterialTheme.colorScheme.primary)
        )
    }
}
