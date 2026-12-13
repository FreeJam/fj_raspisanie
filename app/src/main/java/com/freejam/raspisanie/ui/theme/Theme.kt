package com.freejam.raspisanie.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.freejam.raspisanie.R

// Брендовая палитра FreeJam (BRAND_COLORS.md) — используется как сдержанный строгий акцент
val NeonBlue = Color(0xFF3B82F6)
val NeonPurple = Color(0xFF8B5CF6)
val NeonPink = Color(0xFFF472B6)
val NeonIndigo = Color(0xFF6366F1)
val NeonLilac = Color(0xFFC084FC)
val NeonSky = Color(0xFF38BDF8)
val NeonSlate = Color(0xFF94A3B8)
val IconBg = Color(0xFF14154D)
val OkGreen = Color(0xFF34D399)
val ErrorRed = Color(0xFFFF6B6B)

val NeonGradientStops = listOf(NeonBlue, NeonPurple, NeonPink)
val NeonBrush = Brush.horizontalGradient(NeonGradientStops)

fun neonAt(phase: Float): Color {
    val x = ((phase % 1f) + 1f) % 1f * 3f
    return when {
        x < 1f -> lerp(NeonBlue, NeonPurple, x)
        x < 2f -> lerp(NeonPurple, NeonPink, x - 1f)
        else -> lerp(NeonPink, NeonBlue, x - 2f)
    }
}

@Composable
fun rememberNeonBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "fj-neon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "fj-phase",
    )
    return Brush.linearGradient(
        colors = listOf(neonAt(phase), neonAt(phase + 0.33f), neonAt(phase + 0.66f)),
        start = Offset(0f, 0f),
        end = Offset(600f, 120f),
    )
}

@OptIn(ExperimentalTextApi::class)
private fun variableFont(resId: Int, weight: FontWeight) = Font(
    resId = resId,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

val Inter = FontFamily(
    variableFont(R.font.inter, FontWeight.Normal),
    variableFont(R.font.inter, FontWeight.Medium),
    variableFont(R.font.inter, FontWeight.SemiBold),
    variableFont(R.font.inter, FontWeight.Bold),
    variableFont(R.font.inter, FontWeight.ExtraBold),
)

val SpaceGrotesk = FontFamily(
    variableFont(R.font.space_grotesk, FontWeight.Normal),
    variableFont(R.font.space_grotesk, FontWeight.Medium),
    variableFont(R.font.space_grotesk, FontWeight.SemiBold),
    variableFont(R.font.space_grotesk, FontWeight.Bold),
)

data class RaspPalette(
    val id: String = "",
    val isDark: Boolean,
    val bg: Color,
    val surface: Color,
    val surface2: Color,
    val surface3: Color,
    val line: Color,
    val line2: Color,
    val cellLine: Color,
    val cellLineStrong: Color,
    val ink: Color,
    val ink2: Color,
    val muted: Color,
    val muted2: Color,
    val blue: Color,
    val purple: Color,
    val pink: Color,
) {
    /** Фирменная «неоновая нить» темы — градиент трёх акцентов. */
    fun accentBrush(): Brush = Brush.horizontalGradient(listOf(blue, purple, pink))
}

// Строгая графитовая палитра (BRAND_COLORS.md): спокойные тёмные поверхности, высокий контраст
val DarkPalette = RaspPalette(
    id = "dark",
    isDark = true,
    bg = Color(0xFF0F1115),
    surface = Color(0xFF181B22),
    surface2 = Color(0xFF212530),
    surface3 = Color(0xFF282D3B),
    line = Color(0xFF2D323E),
    line2 = Color(0xFF3A4150),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFFFFFFF),
    ink2 = Color(0xFFD6DBE4),
    muted = Color(0xFF9CA3AF),
    muted2 = Color(0xFFB5BCC8),
    blue = NeonBlue,
    purple = NeonPurple,
    pink = NeonPink,
)

val LightPalette = RaspPalette(
    id = "light",
    isDark = false,
    bg = Color(0xFFF7F8FA),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF0F2F5),
    surface3 = Color(0xFFE4E8EE),
    line = Color(0xFFDDE1E8),
    line2 = Color(0xFFC6CCD6),
    cellLine = Color(0x22111318),
    cellLineStrong = Color(0x40111318),
    ink = Color(0xFF111318),
    ink2 = Color(0xFF333942),
    muted = Color(0xFF5C6472),
    muted2 = Color(0xFF4B5563),
    blue = Color(0xFF2563EB),
    purple = Color(0xFF7C3AED),
    pink = Color(0xFFDB2777),
)

/* ── 10 новых тем ──────────────────────────────────────────────── */

// «Карамелька» — девочкам: светлая, конфетный градиент «клубника-жвачка»
val CandyPalette = RaspPalette(
    id = "candy",
    isDark = false,
    bg = Color(0xFFFFF6FA),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFFFE9F3),
    surface3 = Color(0xFFFDD9EA),
    line = Color(0xFFF5CFE0),
    line2 = Color(0xFFE9B4CE),
    cellLine = Color(0x224A2340),
    cellLineStrong = Color(0x404A2340),
    ink = Color(0xFF4A2340),
    ink2 = Color(0xFF6B3B57),
    muted = Color(0xFFA56B8F),
    muted2 = Color(0xFF8E5B7A),
    blue = Color(0xFFFF4D94),
    purple = Color(0xFFC77DFF),
    pink = Color(0xFFFF80AB),
)

// «Розовый кварц» — девушкам: вечерняя слива, перламутровый перелив
val RosePalette = RaspPalette(
    id = "rose",
    isDark = true,
    bg = Color(0xFF1D1226),
    surface = Color(0xFF2A1B36),
    surface2 = Color(0xFF382547),
    surface3 = Color(0xFF47325A),
    line = Color(0xFF4A3358),
    line2 = Color(0xFF5C4270),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFFFF0F8),
    ink2 = Color(0xFFE9D8F0),
    muted = Color(0xFFB79CC9),
    muted2 = Color(0xFFCBB4DD),
    blue = Color(0xFFF06292),
    purple = Color(0xFFB56CFF),
    pink = Color(0xFFFF9ECD),
)

// «Бордо и золото» — женщинам: глубокое бордо, золотая нить вместо неона
val WinePalette = RaspPalette(
    id = "wine",
    isDark = true,
    bg = Color(0xFF221016),
    surface = Color(0xFF2E171D),
    surface2 = Color(0xFF3D2029),
    surface3 = Color(0xFF4C2A36),
    line = Color(0xFF4E2C36),
    line2 = Color(0xFF603A46),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFF9EDE7),
    ink2 = Color(0xFFE8D5CD),
    muted = Color(0xFFC4A199),
    muted2 = Color(0xFFD6BCB2),
    blue = Color(0xFFD4A853),
    purple = Color(0xFFA3415F),
    pink = Color(0xFFE8B4A0),
)

// «Тёплый свет» — бабушкам: ламповое тепло и максимальный контраст текста
val WarmPalette = RaspPalette(
    id = "warm",
    isDark = false,
    bg = Color(0xFFF7F1E5),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFEFE6D4),
    surface3 = Color(0xFFE3D6BD),
    line = Color(0xFFD8C9AC),
    line2 = Color(0xFFC4B391),
    cellLine = Color(0x222E2A22),
    cellLineStrong = Color(0x402E2A22),
    ink = Color(0xFF2E2A22),
    ink2 = Color(0xFF4A443A),
    muted = Color(0xFF6E6353),
    muted2 = Color(0xFF5C5245),
    blue = Color(0xFFE08A3C),
    purple = Color(0xFFC25B3A),
    pink = Color(0xFF8A7A3C),
)

// «Терминал» — хакерам: фосфорная зелень на чистом чёрном, матричный фон
val TerminalPalette = RaspPalette(
    id = "terminal",
    isDark = true,
    bg = Color(0xFF000000),
    surface = Color(0xFF0A0F0A),
    surface2 = Color(0xFF0F1A0F),
    surface3 = Color(0xFF142614),
    line = Color(0xFF1B301B),
    line2 = Color(0xFF24402A),
    cellLine = Color(0x1600FF41),
    cellLineStrong = Color(0x2800FF41),
    ink = Color(0xFFC9FFD9),
    ink2 = Color(0xFFA8E8B4),
    muted = Color(0xFF4E9E58),
    muted2 = Color(0xFF63B56E),
    blue = Color(0xFF00FF41),
    purple = Color(0xFF00AC4F),
    pink = Color(0xFF007300),
)

// «Неон-поп» — молодёжи: кислотный лайм и электрик, акцент как строб
val NeonPopPalette = RaspPalette(
    id = "neon",
    isDark = true,
    bg = Color(0xFF0E0E12),
    surface = Color(0xFF16161D),
    surface2 = Color(0xFF1F1F29),
    surface3 = Color(0xFF2A2A38),
    line = Color(0xFF2A2A38),
    line2 = Color(0xFF3A3A4C),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFFFFFFF),
    ink2 = Color(0xFFD6DBE4),
    muted = Color(0xFF9C9CB0),
    muted2 = Color(0xFFB0B0C4),
    blue = Color(0xFFB6FF3C),
    purple = Color(0xFF38BDF8),
    pink = Color(0xFFFF3CA6),
)

// «Асфальт» — урбан: сигнальный оранжевый, дорожная разметка на мокром бетоне
val AsphaltPalette = RaspPalette(
    id = "asphalt",
    isDark = true,
    bg = Color(0xFF17181A),
    surface = Color(0xFF202225),
    surface2 = Color(0xFF2A2C2F),
    surface3 = Color(0xFF34373B),
    line = Color(0xFF383B40),
    line2 = Color(0xFF464A50),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFF2F3F5),
    ink2 = Color(0xFFD5D8DC),
    muted = Color(0xFF9AA0A6),
    muted2 = Color(0xFFADB2B8),
    blue = Color(0xFFFF6B1A),
    purple = Color(0xFFF5C518),
    pink = Color(0xFF7FA6B8),
)

// «Чернила и бумага» — литературная: чернильный синий и сургуч вместо неона
val InkPaperPalette = RaspPalette(
    id = "ink",
    isDark = false,
    bg = Color(0xFFF4EEDF),
    surface = Color(0xFFFBF7EC),
    surface2 = Color(0xFFEFE7D2),
    surface3 = Color(0xFFE2D8BC),
    line = Color(0xFFD9CFB4),
    line2 = Color(0xFFC6B995),
    cellLine = Color(0x2223282E),
    cellLineStrong = Color(0x4023282E),
    ink = Color(0xFF23282E),
    ink2 = Color(0xFF3E444C),
    muted = Color(0xFF7A7466),
    muted2 = Color(0xFF5F594A),
    blue = Color(0xFF2F4A6E),
    purple = Color(0xFF8E3B2F),
    pink = Color(0xFFA67C3D),
)

// «Изумруд и бронза» — пушкинская: позолота на тёмном изумруде, ампир
val EmeraldPalette = RaspPalette(
    id = "emerald",
    isDark = true,
    bg = Color(0xFF14211B),
    surface = Color(0xFF1C2B24),
    surface2 = Color(0xFF26382F),
    surface3 = Color(0xFF31463A),
    line = Color(0xFF34493D),
    line2 = Color(0xFF42594B),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFF1EDE2),
    ink2 = Color(0xFFDCD6C6),
    muted = Color(0xFFA8B8AC),
    muted2 = Color(0xFFBCC9BE),
    blue = Color(0xFFC9A24B),
    purple = Color(0xFF2E8B6A),
    pink = Color(0xFF7E2D3E),
)

// «Северное сияние» — живой перелив бирюза→фиолет→лёд на полярной ночи
val AuroraPalette = RaspPalette(
    id = "aurora",
    isDark = true,
    bg = Color(0xFF0B1220),
    surface = Color(0xFF121B2C),
    surface2 = Color(0xFF1A2740),
    surface3 = Color(0xFF243452),
    line = Color(0xFF263A55),
    line2 = Color(0xFF324A6A),
    cellLine = Color(0x16FFFFFF),
    cellLineStrong = Color(0x28FFFFFF),
    ink = Color(0xFFEAF6FF),
    ink2 = Color(0xFFCFE2F2),
    muted = Color(0xFF8FA8C2),
    muted2 = Color(0xFFA5BED4),
    blue = Color(0xFF2DE0A8),
    purple = Color(0xFF7C6CFF),
    pink = Color(0xFF6FD3FF),
)

/** Пункт меню выбора темы. */
data class ThemeInfo(val id: String, val name: String, val sub: String, val palette: RaspPalette)

val themeCatalog = listOf(
    ThemeInfo("dark", "Тёмная (FreeJam)", "фирменная, по умолчанию", DarkPalette),
    ThemeInfo("light", "Молочный рассвет", "чистое утро без единой тени", LightPalette),
    ThemeInfo("auto", "Хамелеон", "как система: днём — свет, ночью — тьма", DarkPalette),
    ThemeInfo("candy", "Клубника в облаках", "сахарная вата, розовые мечты и лето, которого много", CandyPalette),
    ThemeInfo("rose", "Шёлковая орхидея", "перламутровый вечер, когда зажигаются первые огни", RosePalette),
    ThemeInfo("wine", "Бархатное бордо", "золотая нить на вечернем платье — элегантность без слов", WinePalette),
    ThemeInfo("warm", "Тёплый абажур", "бабушкин уют: кресло, плед и чай с малиновым светом", WarmPalette),
    ThemeInfo("terminal", "Цифровой дождь", "фосфорная зелень и поток символов — добро пожаловать в Матрицу", TerminalPalette),
    ThemeInfo("neon", "Витамин Неон", "кислотный лайм и электрик — заряд для ночного движа", NeonPopPalette),
    ThemeInfo("asphalt", "Мокрый асфальт", "оранжевая разметка на бетоне — город, который не спит", AsphaltPalette),
    ThemeInfo("ink", "Сургучная печать", "чернила, бумага верже и письмо, запечатанное сургучом", InkPaperPalette),
    ThemeInfo("emerald", "Агатовый кабинет", "изумруд и золочёная бронза — эпоха, когда поэзия была в моде", EmeraldPalette),
    ThemeInfo("aurora", "Полярная симфония", "бирюза и фиолет над тундрой — небо танцует северный вальс", AuroraPalette),
)

fun paletteForTheme(theme: String, systemDark: Boolean): RaspPalette = when (theme) {
    "auto" -> if (systemDark) DarkPalette else LightPalette
    else -> themeCatalog.firstOrNull { it.id == theme }?.palette ?: DarkPalette
}

val LocalRasp = staticCompositionLocalOf { DarkPalette }

fun categoryColor(cat: String): Color = when (cat) {
    "math", "it" -> NeonBlue
    "sci" -> NeonPurple
    "hum", "lang" -> NeonPink
    "sport" -> NeonSky
    else -> NeonSlate
}

fun categoryLabel(cat: String): String = when (cat) {
    "math" -> "Точные науки"
    "it" -> "ИТ и программирование"
    "sci" -> "Естественные науки"
    "hum" -> "Гуманитарные науки"
    "lang" -> "Языки"
    "sport" -> "Спорт и ОБЗР"
    "extra" -> "Курс по выбору"
    else -> "Общий курс"
}

fun dayAccent(index: Int): Color = when (index) {
    0 -> NeonBlue
    1 -> NeonIndigo
    2 -> NeonPurple
    3 -> NeonLilac
    else -> NeonPink
}

@Composable
fun RaspTheme(theme: String, content: @Composable () -> Unit) {
    val p = paletteForTheme(theme, isSystemInDarkTheme())
    val scheme = if (p.isDark) {
        darkColorScheme(
            primary = p.purple,
            onPrimary = Color.White,
            secondary = p.blue,
            tertiary = p.pink,
            background = p.bg,
            onBackground = p.ink,
            surface = p.surface,
            onSurface = p.ink,
            surfaceVariant = p.surface2,
            onSurfaceVariant = p.muted,
            surfaceContainerHigh = p.surface2,
            surfaceContainerHighest = p.surface3,
            outline = p.line,
            outlineVariant = p.line2,
            error = ErrorRed,
        )
    } else {
        lightColorScheme(
            primary = p.purple,
            onPrimary = Color.White,
            secondary = p.blue,
            tertiary = p.pink,
            background = p.bg,
            onBackground = p.ink,
            surface = p.surface,
            onSurface = p.ink,
            surfaceVariant = p.surface2,
            onSurfaceVariant = p.muted,
            surfaceContainerHigh = p.surface2,
            surfaceContainerHighest = p.surface3,
            outline = p.line,
            outlineVariant = p.line2,
            error = ErrorRed,
        )
    }
    CompositionLocalProvider(LocalRasp provides p) {
        MaterialTheme(
            colorScheme = scheme,
            content = content,
        )
    }
}
