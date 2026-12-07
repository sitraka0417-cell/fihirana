package mg.sitraka.fihirana

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

data class Accent(val name: String, val light: Color, val dark: Color)

val Accents = listOf(
    Accent("Teal", Color(0xFF0B8FB0), Color(0xFF22D3EE)),
    Accent("Indigo", Color(0xFF3949AB), Color(0xFF9FA8FF)),
    Accent("Emeraude", Color(0xFF15803D), Color(0xFF4ADE80)),
    Accent("Rose", Color(0xFFBE185D), Color(0xFFF472B6)),
    Accent("Ambre", Color(0xFFB45309), Color(0xFFFBBF24)),
    Accent("Violet", Color(0xFF6D28D9), Color(0xFFC4B5FD)),
)

val HighlightColors = listOf(
    Color(0x66FFD54F), // 1 mavo
    Color(0x6681C784), // 2 maitso
    Color(0x6664B5F6), // 3 manga
    Color(0x66F48FB1), // 4 mavokely
    Color(0x66FFB74D), // 5 volomboasary
)

@Immutable
class Extra(
    val dark: Boolean,
    val heading: Color,
    val verseNum: Color,
    val card: Color,
    val muted: Color,
    val heroA: Color,
    val heroB: Color,
    val hairline: Color,
    // Design « verre 3D » : fond dégradé, cartes, liseré lumineux, lueur, or.
    val bgTop: Color,
    val bgBottom: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val rimTop: Color,
    val rimBottom: Color,
    val glow: Color,
    val gold: Color,
)

val LocalExtra = staticCompositionLocalOf<Extra> { error("Extra non fourni") }

@Composable
fun isDarkMode(): Boolean = when (Prefs.themeMode) {
    1 -> false
    2 -> true
    else -> isSystemInDarkTheme()
}

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Medium, fontSize = 14.sp),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val dark = isDarkMode()
    val acc = Accents[Prefs.accent.coerceIn(0, Accents.size - 1)]
    val bgDark = Color(0xFF040A1B)
    val scheme = if (dark) {
        val prim = acc.dark
        darkColorScheme(
            primary = prim,
            onPrimary = Color(0xFF031A24),
            primaryContainer = lerp(Color(0xFF0C2048), prim, 0.26f),
            onPrimaryContainer = Color(0xFFEAF6FF),
            secondary = lerp(prim, Color.White, 0.25f),
            onSecondary = Color(0xFF031A24),
            secondaryContainer = Color(0xFF173467),
            onSecondaryContainer = Color(0xFFE3EEFF),
            background = bgDark,
            onBackground = Color(0xFFEAF1FF),
            surface = Color(0xFF0C2048),
            onSurface = Color(0xFFEAF1FF),
            surfaceVariant = Color(0xFF16336B),
            onSurfaceVariant = Color(0xFFAFC4EA),
            outline = Color(0xFF2E5190),
            outlineVariant = Color(0xFF1C3C7A),
        )
    } else {
        val prim = acc.light
        lightColorScheme(
            primary = prim,
            onPrimary = Color.White,
            primaryContainer = lerp(Color.White, prim, 0.16f),
            onPrimaryContainer = lerp(Color(0xFF06142E), prim, 0.55f),
            secondary = lerp(prim, Color.Black, 0.2f),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFDCE8F8),
            onSecondaryContainer = Color(0xFF0B1B3A),
            background = Color(0xFFD9E9FA),
            onBackground = Color(0xFF0B1B3A),
            surface = Color.White,
            onSurface = Color(0xFF0B1B3A),
            surfaceVariant = Color(0xFFE2EDFB),
            onSurfaceVariant = Color(0xFF4A5F86),
            outline = Color(0xFF9DB4D6),
            outlineVariant = Color(0xFFC9D9EE),
        )
    }
    val main = acc.light
    val extra = Extra(
        dark = dark,
        heading = if (dark) Color(0xFF5CB0FF) else Color(0xFF1565C0),
        verseNum = if (dark) Color(0xFFFFC83D) else Color(0xFFB26A00),
        card = if (dark) Color(0xFF0C2048) else Color.White,
        muted = if (dark) Color(0xFF8FA8D6) else Color(0xFF5C6F94),
        heroA = lerp(Color(0xFF0B2A66), main, 0.25f),
        heroB = Color(0xFF040A1A),
        hairline = if (dark) Color(0xFF1C3C7A) else Color(0xFFC9D9EE),
        bgTop = if (dark) Color(0xFF0B1F45) else Color(0xFFEAF4FF),
        bgBottom = if (dark) Color(0xFF040A1B) else Color(0xFFD3E5F9),
        cardTop = if (dark) Color(0xFF12306A) else Color.White,
        cardBottom = if (dark) Color(0xFF0A1C42) else Color(0xFFEAF2FD),
        rimTop = if (dark) Color(0xCC3DE0FF) else Color(0xFFFFFFFF),
        rimBottom = if (dark) Color(0x551E6FD9) else Color(0x663B82D6),
        glow = if (dark) Color(0xFF22D3EE) else Color(0xFF3B82D6),
        gold = if (dark) Color(0xFFFFC83D) else Color(0xFFC98A00),
    )
    CompositionLocalProvider(LocalExtra provides extra) {
        MaterialTheme(colorScheme = scheme, typography = AppTypography) {
            CompositionLocalProvider(LocalContentColor provides scheme.onBackground, content = content)
        }
    }
}
