package kz.ln.shop.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ShopColorScheme = darkColorScheme(
    primary = PapayaOrange,
    onPrimary = Asphalt,
    primaryContainer = PapayaDark,
    onPrimaryContainer = TextPrimary,
    secondary = McLarenBlue,
    onSecondary = Asphalt,
    background = Asphalt,
    onBackground = TextPrimary,
    surface = Carbon,
    onSurface = TextPrimary,
    surfaceVariant = CarbonLight,
    onSurfaceVariant = TextSecondary
)

@Composable
fun ShopTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ShopColorScheme,
        typography = Typography,
        content = content
    )
}