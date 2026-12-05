package kg.barakat.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import kg.barakat.core.designsystem.resources.Res
import kg.barakat.core.designsystem.resources.inter_bold
import kg.barakat.core.designsystem.resources.inter_medium
import kg.barakat.core.designsystem.resources.inter_regular
import kg.barakat.core.designsystem.resources.inter_semibold
import org.jetbrains.compose.resources.Font

object BarakatColors {
    val Emerald900 = Color(0xFF073D2F)
    val Emerald700 = Color(0xFF0B5D47)
    val Emerald500 = Color(0xFF16855F)
    val Emerald100 = Color(0xFFDDF2E9)
    val Gold500 = Color(0xFFF2B233)
    val Gold900 = Color(0xFF3D2A02)
    val Gold100 = Color(0xFFFCEFD2)
    val Ink = Color(0xFF10231D)
    val InkMuted = Color(0xFF56665F)
    val OnBrand = Color(0xFFFFFFFF)
    val OnBrandMuted = Color(0xFFA9DCC7)
    val Surface = Color(0xFFF3F6F4)
    val Card = Color(0xFFFFFFFF)
    val Line = Color(0xFFE2E8E5)
    val Danger500 = Color(0xFFC2412D)
    val Danger100 = Color(0xFFFBE6E1)
}

@Immutable
data class BarakatSpacing(
    val s1: Dp = 4.dp,
    val s2: Dp = 8.dp,
    val s3: Dp = 12.dp,
    val s4: Dp = 16.dp,
    val s5: Dp = 24.dp,
    val s6: Dp = 32.dp,
    val tapMin: Dp = 52.dp,
    val iconMd: Dp = 24.dp,
)

object BarakatRadius {
    val sm = 10.dp
    val md = 16.dp
    val lg = 24.dp
    val pill = 999.dp
}

@Composable
fun interFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold),
    Font(Res.font.inter_bold, FontWeight.Bold),
)

@Immutable
data class BarakatType(
    val family: FontFamily = FontFamily.Default,
    val amountHero: TextStyle = family.style(FontWeight.Bold, 40, 44, -0.02f, tabular = true),
    val amount: TextStyle = family.style(FontWeight.Bold, 20, 26, -0.01f, tabular = true),
    val title: TextStyle = family.style(FontWeight.Bold, 24, 30, -0.01f),
    val heading: TextStyle = family.style(FontWeight.SemiBold, 18, 24),
    val body: TextStyle = family.style(FontWeight.Normal, 16, 24),
    val label: TextStyle = family.style(FontWeight.Medium, 14, 20),
    val caption: TextStyle = family.style(FontWeight.Normal, 13, 18),
    val button: TextStyle = family.style(FontWeight.SemiBold, 17, 17),
)

private fun FontFamily.style(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    tracking: Float = 0f,
    tabular: Boolean = false,
) = TextStyle(
    fontFamily = this,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = if (tabular) "tnum" else null,
)

val LocalBarakatSpacing = staticCompositionLocalOf { BarakatSpacing() }
val LocalBarakatType = staticCompositionLocalOf { BarakatType() }

private val LightScheme = lightColorScheme(
    primary = BarakatColors.Emerald700,
    onPrimary = BarakatColors.OnBrand,
    primaryContainer = BarakatColors.Emerald100,
    onPrimaryContainer = BarakatColors.Emerald900,
    secondary = BarakatColors.Gold500,
    onSecondary = BarakatColors.Gold900,
    secondaryContainer = BarakatColors.Gold100,
    onSecondaryContainer = BarakatColors.Gold900,
    tertiary = BarakatColors.Emerald500,
    background = BarakatColors.Surface,
    onBackground = BarakatColors.Ink,
    surface = BarakatColors.Card,
    onSurface = BarakatColors.Ink,
    surfaceVariant = BarakatColors.Surface,
    onSurfaceVariant = BarakatColors.InkMuted,
    outline = BarakatColors.Line,
    outlineVariant = BarakatColors.Line,
    error = BarakatColors.Danger500,
    onError = BarakatColors.OnBrand,
    errorContainer = BarakatColors.Danger100,
    onErrorContainer = BarakatColors.Danger500,
)

@OptIn(ExperimentalMaterial3Api::class)
private val BarakatRipple = RippleConfiguration(
    color = BarakatColors.Emerald700,
    rippleAlpha = RippleAlpha(
        draggedAlpha = 0.08f,
        focusedAlpha = 0.08f,
        hoveredAlpha = 0.04f,
        pressedAlpha = 0.10f,
    ),
)

private val BarakatShapes = Shapes(
    extraSmall = RoundedCornerShape(BarakatRadius.sm),
    small = RoundedCornerShape(BarakatRadius.sm),
    medium = RoundedCornerShape(BarakatRadius.md),
    large = RoundedCornerShape(BarakatRadius.lg),
    extraLarge = RoundedCornerShape(BarakatRadius.lg),
)

@Composable
fun BarakatTheme(content: @Composable () -> Unit) {
    val type = BarakatType(family = interFamily())
    CompositionLocalProvider(
        LocalBarakatSpacing provides BarakatSpacing(),
        LocalBarakatType provides type,
        LocalRippleConfiguration provides BarakatRipple,
    ) {
        MaterialTheme(
            colorScheme = LightScheme,
            shapes = BarakatShapes,
            typography = Typography(
                displaySmall = type.amountHero,
                headlineSmall = type.title,
                titleLarge = type.amount,
                titleMedium = type.heading,
                bodyLarge = type.body,
                bodyMedium = type.body,
                labelLarge = type.button,
                labelMedium = type.label,
                bodySmall = type.caption,
                labelSmall = type.caption,
            ),
            content = content,
        )
    }
}

object Barakat {
    val spacing: BarakatSpacing @Composable get() = LocalBarakatSpacing.current
    val type: BarakatType @Composable get() = LocalBarakatType.current
}
