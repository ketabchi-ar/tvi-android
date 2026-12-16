package ir.tvi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import ir.tvi.app.R

val TviBackground = Color(0xFF0E0E11)
val TviSurface = Color(0xFF18181C)
val TviSurfaceBorder = Color(0xFF232329)
val TviTagBg = Color(0xFF2C2C32)
val TviYellow = Color(0xFFFFD400)
val TviTextPrimary = Color(0xFFFFFFFF)
val TviTextSecondary = Color(0xFF8E8E93)
val TviTextLight = Color(0xFFC7C7CC)
val TviGreenCheck = Color(0xFF34C759)
val TviBlueAccent = Color(0xFF38BDF8)

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_bold, FontWeight.Bold)
)

private val BaseTypography = Typography()
val TviTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = VazirmatnFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = VazirmatnFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = VazirmatnFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = VazirmatnFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = VazirmatnFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = VazirmatnFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = VazirmatnFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = VazirmatnFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = VazirmatnFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = VazirmatnFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = VazirmatnFontFamily)
)

private val TviColorScheme = darkColorScheme(
    primary = TviYellow,
    onPrimary = Color.Black,
    background = TviBackground,
    onBackground = TviTextPrimary,
    surface = TviSurface,
    onSurface = TviTextPrimary,
    secondary = Color(0xFF38BDF8)
)

@Composable
fun TviTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TviColorScheme,
        typography = TviTypography,
        content = content
    )
}
