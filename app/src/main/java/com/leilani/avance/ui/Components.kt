package com.leilani.avance.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Card(modifier: Modifier = Modifier, borderColor: Color = CardBorder, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .border(1.dp, borderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        content = content,
    )
}

@Composable
fun T(text: String, size: TextUnit = 14.sp, color: Color = TextC, bold: Boolean = false, modifier: Modifier = Modifier, align: TextAlign? = null) {
    Text(text, modifier = modifier, fontSize = size, color = color, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal, textAlign = align, lineHeight = size * 1.3)
}

@Composable
fun Header(sub: String, title: String, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            T(sub, 13.sp, Muted)
            T(title, 22.sp, bold = true)
        }
        trailing()
    }
}

@Composable
fun Bar(fraction: Float, color: Color, height: Dp = 8.dp) {
    Box(Modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(6.dp)).background(Track)) {
        Box(Modifier.fillMaxWidth(fraction.coerceIn(0f, 1f)).fillMaxHeight().clip(RoundedCornerShape(6.dp)).background(color))
    }
}

@Composable
fun Pill(text: String, fg: Color = Lime, bg: Color = fg.copy(alpha = 0.14f), onClick: (() -> Unit)? = null) {
    Box(
        Modifier.clip(RoundedCornerShape(20.dp)).background(bg)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) { T(text, 12.sp, fg, bold = true) }
}

@Composable
fun Check(checked: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(26.dp).clip(RoundedCornerShape(7.dp))
            .background(if (checked) Lime else Color.Transparent)
            .border(2.dp, if (checked) Lime else Color(0xFF444444), RoundedCornerShape(7.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
    ) { if (checked) T("✓", 14.sp, Color.Black, bold = true) }
}

@Composable
fun OutlineBtn(text: String, color: Color = Lime, modifier: Modifier = Modifier, filled: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(if (filled) color else Color.Transparent)
            .border(BorderStroke(1.dp, color), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) { T(text, 13.sp, if (filled) Color.Black else color, bold = true, align = TextAlign.Center) }
}

@Composable
fun MainBtn(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) =
    OutlineBtn(text, Lime, modifier.fillMaxWidth().padding(top = 10.dp), filled = true, onClick = onClick)

@Composable
fun NumField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "", label: String? = null) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() || it == '.' || it == ',' }) },
        modifier = modifier,
        singleLine = true,
        label = if (label != null) { { Text(label, fontSize = 11.sp) } } else null,
        placeholder = { Text(placeholder, color = Muted, fontSize = 13.sp) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = LocalTextStyle.current.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, color = TextC),
    )
}

@Composable
fun Divider() = HorizontalDivider(color = Color(0xFF222222))

fun String.toD(): Double? = replace(',', '.').toDoubleOrNull()

@Composable
fun CellField(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier, placeholder: String = "") {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() || it == '.' || it == ',' }.take(6)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = androidx.compose.ui.text.TextStyle(color = TextC, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(Lime),
        modifier = modifier,
        decorationBox = { inner ->
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF232623)).padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (value.isEmpty()) T(placeholder, 15.sp, Color(0xFF666666), align = TextAlign.Center)
                inner()
            }
        },
    )
}
