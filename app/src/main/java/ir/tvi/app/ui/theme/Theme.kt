package ir.tvi.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val TviBackground = Color(0xFF0D0D0F)
val TviSurface = Color(0xFF18181C)
val TviSurfaceBorder = Color(0xFF232329)
val TviYellow = Color(0xFFFFD400)
val TviTextPrimary = Color(0xFFFFFFFF)
val TviTextSecondary = Color(0xFF8E8E93)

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
        content = content
    )
}
