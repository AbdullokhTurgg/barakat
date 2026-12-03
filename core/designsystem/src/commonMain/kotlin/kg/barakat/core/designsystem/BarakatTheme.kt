package kg.barakat.core.designsystem

// Тема Barakat для Compose Multiplatform, собрана из design/tokens.json.
// Шрифт Inter — composeResources/font. Цифры — моноширинные (tnum).

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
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

// ---------- Цвета (tokens.json → color) ----------
object BarakatColors {
    val Emerald900 = Color(0xFF073D2F) // текст на emerald-100, нажатый герой
    val Emerald700 = Color(0xFF0B5D47) // бренд: карточка прибыли, активная вкладка
    val Emerald500 = Color(0xFF16855F) // доход «+», ссылки, фокус
    val Emerald100 = Color(0xFFDDF2E9) // светлая заливка, фон иконок «приход»
    val Gold500 = Color(0xFFF2B233)    // ОДНА главная кнопка на экране
    val Gold900 = Color(0xFF3D2A02)    // текст на золоте
    val Gold100 = Color(0xFFFCEFD2)    // подсказки о складе
    val Ink = Color(0xFF10231D)        // основной текст
    val InkMuted = Color(0xFF56665F)   // подписи
    val OnBrand = Color(0xFFFFFFFF)
    val OnBrandMuted = Color(0xFFA9DCC7)
    val Surface = Color(0xFFF3F6F4)    // фон экрана
    val Card = Color(0xFFFFFFFF)
    val Line = Color(0xFFE2E8E5)
    val Danger500 = Color(0xFFC2412D)  // расход «−», просрочка — всегда со знаком или словом
    val Danger100 = Color(0xFFFBE6E1)
}

// ---------- Отступы, радиусы, размеры ----------
@Immutable
data class BarakatSpacing(
    val s1: Dp = 4.dp,   // между суммой и подписью
    val s2: Dp = 8.dp,   // внутри строк
    val s3: Dp = 12.dp,  // между карточками
    val s4: Dp = 16.dp,  // поля экрана, отступ карточки
    val s5: Dp = 24.dp,  // между разделами, отступ героя
    val s6: Dp = 32.dp,  // онбординг
    val tapMin: Dp = 52.dp, // минимальная высота кнопок и строк (пользователи 40+)
    val iconMd: Dp = 24.dp,
)

object BarakatRadius {
    val sm = 10.dp
    val md = 16.dp
    val lg = 24.dp
    val pill = 999.dp
}

// ---------- Шрифт ----------
// Inter (OFL, см. INTER_LICENSE.txt): кириллица, узбекские ў қ ғ ҳ и латиница с oʻ gʻ.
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
    val amountHero: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.02).em, fontFeatureSettings = "tnum"),
    val amount: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.01).em, fontFeatureSettings = "tnum"),
    val title: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.01).em),
    val heading: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
    val body: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp), // не меньше 16sp
    val label: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp),
    val caption: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp), // минимум в приложении
    val button: TextStyle = TextStyle(fontFamily = family, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 17.sp),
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
    ) {
        MaterialTheme(
            colorScheme = LightScheme, // тёмной темы в MVP нет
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
