package com.barprep.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

data class BarPrepPalette(
    val isDark: Boolean,
    val canvas: Color,
    val elevated: Color,
    val elevatedBorder: Color,
    val primaryText: Color,
    val secondaryText: Color,
    val captionText: Color,
    val sageMoss: Color,
    val softEucalyptus: Color,
    val goldenCrema: Color,
    val roastedTerracotta: Color,
    val slateJuniper: Color,
    val oatLinen: Color,
    val warmOlive: Color,
    val warmOatCream: Color,
    val glassChrome: Color,
    val glassBorder: Color,
)

val DarkOlivePalette = BarPrepPalette(
    isDark = true,
    canvas = Color(0xFF303D2E),
    elevated = Color(0xFF41513D),
    elevatedBorder = Color(0x24EFEADF), // rgba(239, 234, 223, 0.14)
    primaryText = Color(0xFFEFEADF),
    secondaryText = Color(0xB3D8CEBC), // 70% Warm Linen Sand
    captionText = Color(0x99D8CEBC),   // 60% Warm Linen Sand
    sageMoss = Color(0xFF6B8064),
    softEucalyptus = Color(0xFF93A88B),
    goldenCrema = Color(0xFFD9B878),
    roastedTerracotta = Color(0xFFC87D55),
    slateJuniper = Color(0xFF5A7478),
    oatLinen = Color(0xFFE4DCCD),
    warmOlive = Color(0xFF303D2E),
    warmOatCream = Color(0xFFEFEADF),
    glassChrome = Color(0xEB263124),
    glassBorder = Color(0x33EFEADF),
)

val WarmOatLightPalette = BarPrepPalette(
    isDark = false,
    canvas = Color(0xFFEFEADF),
    elevated = Color(0xFFF7F3EA),
    elevatedBorder = Color(0x1F303D2E),
    primaryText = Color(0xFF303D2E),
    secondaryText = Color(0xB3303D2E),
    captionText = Color(0x99303D2E),
    sageMoss = Color(0xFF6B8064),
    softEucalyptus = Color(0xFF93A88B),
    goldenCrema = Color(0xFFD9B878),
    roastedTerracotta = Color(0xFFC87D55),
    slateJuniper = Color(0xFF5A7478),
    oatLinen = Color(0xFFE4DCCD),
    warmOlive = Color(0xFF303D2E),
    warmOatCream = Color(0xFFEFEADF),
    glassChrome = Color(0xF0F7F3EA),
    glassBorder = Color(0x26303D2E),
)

val LocalBarPrepPalette = staticCompositionLocalOf { DarkOlivePalette }

@Composable
fun ProvideBarPrepPalette(
    darkTheme: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = if (darkTheme) DarkOlivePalette else WarmOatLightPalette
    CompositionLocalProvider(LocalBarPrepPalette provides palette, content = content)
}

fun TextStyle.tabular(): TextStyle = this.copy(fontFeatureSettings = "tnum")
