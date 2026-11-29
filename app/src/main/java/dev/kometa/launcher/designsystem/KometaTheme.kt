package dev.kometa.launcher.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import dev.kometa.launcher.R

private val Outfit = FontFamily(
    Font(R.font.outfit_regular, FontWeight.Normal),
    Font(R.font.outfit_medium, FontWeight.Medium),
    Font(R.font.outfit_semibold, FontWeight.SemiBold),
)

private val Gauge = FontFamily(
    Font(R.font.barlow_condensed_light, FontWeight.Light),
    Font(R.font.barlow_condensed_regular, FontWeight.Normal),
    Font(R.font.barlow_condensed_medium, FontWeight.Medium),
)

@Immutable
data class KometaColors(
    val background: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val amber: Color,
    val amberSoft: Color,
    val steel: Color,
    val line: Color,
    val danger: Color,
    val onAmber: Color,
)

@Immutable
data class KometaType(
    val gauge: TextStyle,
    val display: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val eyebrow: TextStyle,
    val dock: TextStyle,
)

private val NightColors = KometaColors(
    background = Color(0xFF0C0D10),
    surface = Color(0xFF171A20),
    ink = Color(0xFFF3F0E8),
    muted = Color(0xFFC9C3B6),
    amber = Color(0xFFE8A317),
    amberSoft = Color(0xFF3A2E16),
    steel = Color(0xFF9BB8C9),
    line = Color(0xFF2C313A),
    danger = Color(0xFFD4654E),
    onAmber = Color(0xFF1A1408),
)

private val DayColors = KometaColors(
    background = Color(0xFFE7E1D6),
    surface = Color(0xFFF7F4EE),
    ink = Color(0xFF1C1915),
    muted = Color(0xFF5C564C),
    amber = Color(0xFF8F5A09),
    amberSoft = Color(0xFFF0E2C4),
    steel = Color(0xFF2C6278),
    line = Color(0xFFD5CFC3),
    danger = Color(0xFF9E3B2F),
    onAmber = Color(0xFFFFF8EC),
)

private val Type = KometaType(
    gauge = TextStyle(
        fontFamily = Gauge,
        fontWeight = FontWeight.Light,
        fontSize = 92.sp,
        lineHeight = 92.sp,
        letterSpacing = (-1.5).sp,
    ),
    display = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
    ),
    title = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp,
    ),
    body = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    eyebrow = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.8.sp,
    ),
    dock = TextStyle(
        fontFamily = Outfit,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 16.sp,
    ),
)

private val LocalColors = staticCompositionLocalOf { NightColors }
private val LocalType = staticCompositionLocalOf { Type }

object KometaTheme {
    val colors: KometaColors
        @Composable get() = LocalColors.current

    val type: KometaType
        @Composable get() = LocalType.current
}

@Composable
fun KometaTheme(night: Boolean, content: @Composable () -> Unit) {
    val colors = if (night) NightColors else DayColors
    val scheme = if (night) {
        darkColorScheme(
            primary = colors.amber,
            onPrimary = colors.onAmber,
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.ink,
            onSurface = colors.ink,
        )
    } else {
        lightColorScheme(
            primary = colors.amber,
            onPrimary = colors.onAmber,
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.ink,
            onSurface = colors.ink,
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography(bodyLarge = Type.body, titleLarge = Type.title),
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            LocalColors provides colors,
            LocalType provides Type,
            content = content,
        )
    }
}
