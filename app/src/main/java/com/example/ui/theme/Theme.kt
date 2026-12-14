package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.data.model.AppThemeOption
import com.example.data.model.MakerGlassContrast
import com.example.data.model.MakerUiConfig

@Immutable
data class GlassTokens(
    val isDark: Boolean,
    val backgroundStart: Color,
    val backgroundMiddle: Color,
    val backgroundEnd: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val glassSurface: Color,
    val glassSurfaceStrong: Color,
    val glassBorder: Color,
    val navBarSurface: Color,
    val chipUnselected: Color,
    val accentColor: Color,
    val swatchPreview: Color
)

val LocalGlassTokens = staticCompositionLocalOf {
    glassTokensFor(AppThemeOption.GREEN)
}

val LocalMakerUiConfig = staticCompositionLocalOf {
    MakerUiConfig()
}

fun glassTokensFor(option: AppThemeOption): GlassTokens = when (option) {
    AppThemeOption.ORANGE -> GlassTokens(
        isDark = false,
        backgroundStart = Color(0xFFFFF8F0),
        backgroundMiddle = Color(0xFFFFEFE0),
        backgroundEnd = Color(0xFFFFE5CC),
        orbPrimary = Color(0x33FB923C),
        orbSecondary = Color(0x2AFBBF24),
        glassSurface = Color(0xF5FFFFFF),
        glassSurfaceStrong = Color(0xFAFFFFFF),
        glassBorder = Color(0xCCFDBA74),
        navBarSurface = Color(0xF7FFFDFB),
        chipUnselected = Color(0xCCFFEDD5),
        accentColor = Color(0xFFEA580C),
        swatchPreview = Color(0xFFFB923C)
    )
    AppThemeOption.GREEN -> GlassTokens(
        isDark = false,
        backgroundStart = Color(0xFFF3FBF7),
        backgroundMiddle = Color(0xFFE7F6EE),
        backgroundEnd = Color(0xFFD9F0E4),
        orbPrimary = Color(0x3034D399),
        orbSecondary = Color(0x286EE7B7),
        glassSurface = Color(0xF5FFFFFF),
        glassSurfaceStrong = Color(0xFAFFFFFF),
        glassBorder = Color(0xCC86EFAC),
        navBarSurface = Color(0xF7FAFFFC),
        chipUnselected = Color(0xCCD1FAE5),
        accentColor = Color(0xFF059669),
        swatchPreview = Color(0xFF34D399)
    )
    AppThemeOption.SKY_BLUE -> GlassTokens(
        isDark = false,
        backgroundStart = Color(0xFFF2F8FF),
        backgroundMiddle = Color(0xFFE5F1FF),
        backgroundEnd = Color(0xFFD6E9FF),
        orbPrimary = Color(0x3038BDF8),
        orbSecondary = Color(0x287DD3FC),
        glassSurface = Color(0xF5FFFFFF),
        glassSurfaceStrong = Color(0xFAFFFFFF),
        glassBorder = Color(0xCC93C5FD),
        navBarSurface = Color(0xF7FAFDFE),
        chipUnselected = Color(0xCCE0F2FE),
        accentColor = Color(0xFF0284C7),
        swatchPreview = Color(0xFF38BDF8)
    )
    AppThemeOption.PINK -> GlassTokens(
        isDark = false,
        backgroundStart = Color(0xFFFFF5F9),
        backgroundMiddle = Color(0xFFFFEBF3),
        backgroundEnd = Color(0xFFFCE0EC),
        orbPrimary = Color(0x30F472B6),
        orbSecondary = Color(0x28F9A8D4),
        glassSurface = Color(0xF5FFFFFF),
        glassSurfaceStrong = Color(0xFAFFFFFF),
        glassBorder = Color(0xCCF9A8D4),
        navBarSurface = Color(0xF7FFFBFC),
        chipUnselected = Color(0xCCFCE7F3),
        accentColor = Color(0xFFDB2777),
        swatchPreview = Color(0xFFF472B6)
    )
    AppThemeOption.LAVENDER -> GlassTokens(
        isDark = false,
        backgroundStart = Color(0xFFF7F4FF),
        backgroundMiddle = Color(0xFFEEE8FF),
        backgroundEnd = Color(0xFFE4DBFE),
        orbPrimary = Color(0x30A78BFA),
        orbSecondary = Color(0x28C4B5FD),
        glassSurface = Color(0xF5FFFFFF),
        glassSurfaceStrong = Color(0xFAFFFFFF),
        glassBorder = Color(0xCCC4B5FD),
        navBarSurface = Color(0xF7FCF9FF),
        chipUnselected = Color(0xCCEDE9FE),
        accentColor = Color(0xFF7C3AED),
        swatchPreview = Color(0xFFA78BFA)
    )
    AppThemeOption.BLACK -> GlassTokens(
        isDark = true,
        backgroundStart = Color(0xFF07090E),
        backgroundMiddle = Color(0xFF0C1018),
        backgroundEnd = Color(0xFF111724),
        orbPrimary = Color(0x2810B981),
        orbSecondary = Color(0x22F59E0B),
        glassSurface = Color(0xF0151C29),
        glassSurfaceStrong = Color(0xF71A2232),
        glassBorder = Color(0x6694A3B8),
        navBarSurface = Color(0xF7111722),
        chipUnselected = Color(0xCC1E293B),
        accentColor = Color(0xFF34D399),
        swatchPreview = Color(0xFF111827)
    )
}

fun colorSchemeFor(option: AppThemeOption): ColorScheme = when (option) {
    AppThemeOption.ORANGE -> lightColorScheme(
        primary = Color(0xFFEA580C),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFFEDD5),
        onPrimaryContainer = Color(0xFF7C2D12),
        secondary = Color(0xFFD97706),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFEF3C7),
        onSecondaryContainer = Color(0xFF78350F),
        background = Color(0xFFFFFBF7),
        onBackground = Color(0xFF1E1B18),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1E1B18),
        surfaceVariant = Color(0xFFFFF3E6),
        onSurfaceVariant = Color(0xFF5C4D42),
        outline = Color(0xFFE5C8AE)
    )
    AppThemeOption.GREEN -> lightColorScheme(
        primary = Color(0xFF059669),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD1FAE5),
        onPrimaryContainer = Color(0xFF064E3B),
        secondary = Color(0xFF0D9488),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCCFBF1),
        onSecondaryContainer = Color(0xFF134E4A),
        background = Color(0xFFF8FCFA),
        onBackground = Color(0xFF111C18),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF111C18),
        surfaceVariant = Color(0xFFEAF7F1),
        onSurfaceVariant = Color(0xFF425950),
        outline = Color(0xFFB2DFCE)
    )
    AppThemeOption.SKY_BLUE -> lightColorScheme(
        primary = Color(0xFF0284C7),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFE0F2FE),
        onPrimaryContainer = Color(0xFF0C4A6E),
        secondary = Color(0xFF2563EB),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFDBEAFE),
        onSecondaryContainer = Color(0xFF1E3A8A),
        background = Color(0xFFF7FBFF),
        onBackground = Color(0xFF0F172A),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF0F172A),
        surfaceVariant = Color(0xFFEAF4FF),
        onSurfaceVariant = Color(0xFF475569),
        outline = Color(0xFFBAE6FD)
    )
    AppThemeOption.PINK -> lightColorScheme(
        primary = Color(0xFFDB2777),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFFCE7F3),
        onPrimaryContainer = Color(0xFF831843),
        secondary = Color(0xFFE11D48),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFFE4E6),
        onSecondaryContainer = Color(0xFF881337),
        background = Color(0xFFFFF9FB),
        onBackground = Color(0xFF23131B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF23131B),
        surfaceVariant = Color(0xFFFDF0F6),
        onSurfaceVariant = Color(0xFF6B4858),
        outline = Color(0xFFF5C2D7)
    )
    AppThemeOption.LAVENDER -> lightColorScheme(
        primary = Color(0xFF7C3AED),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFEDE9FE),
        onPrimaryContainer = Color(0xFF4C1D95),
        secondary = Color(0xFF6366F1),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0E7FF),
        onSecondaryContainer = Color(0xFF312E81),
        background = Color(0xFFFAF9FF),
        onBackground = Color(0xFF1A1625),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1625),
        surfaceVariant = Color(0xFFF3EEFF),
        onSurfaceVariant = Color(0xFF534B69),
        outline = Color(0xFFD5C8F8)
    )
    AppThemeOption.BLACK -> darkColorScheme(
        primary = Color(0xFF34D399),
        onPrimary = Color(0xFF042F21),
        primaryContainer = Color(0xFF064E3B),
        onPrimaryContainer = Color(0xFFA7F3D0),
        secondary = Color(0xFFFBBF24),
        onSecondary = Color(0xFF3B2500),
        secondaryContainer = Color(0xFF451A03),
        onSecondaryContainer = Color(0xFFFDE68A),
        background = Color(0xFF080A0F),
        onBackground = Color(0xFFF8FAFC),
        surface = Color(0xFF131824),
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = Color(0xFF1C2333),
        onSurfaceVariant = Color(0xFF94A3B8),
        outline = Color(0xFF334155)
    )
}

private fun applyMakerContrast(tokens: GlassTokens, contrast: MakerGlassContrast): GlassTokens = when (contrast) {
    MakerGlassContrast.STANDARD -> tokens
    MakerGlassContrast.SOFT -> tokens.copy(
        glassSurface = tokens.glassSurface.copy(alpha = if (tokens.isDark) 0.78f else 0.84f),
        glassSurfaceStrong = tokens.glassSurfaceStrong.copy(alpha = if (tokens.isDark) 0.86f else 0.90f),
        glassBorder = tokens.glassBorder.copy(alpha = 0.48f)
    )
    MakerGlassContrast.HIGH -> tokens.copy(
        glassSurface = tokens.glassSurface.copy(alpha = 0.98f),
        glassSurfaceStrong = tokens.glassSurfaceStrong.copy(alpha = 1.0f),
        glassBorder = tokens.accentColor.copy(alpha = 0.82f)
    )
}

@Composable
fun UdvabonTheme(
    themeOption: AppThemeOption = AppThemeOption.GREEN,
    makerUiConfig: MakerUiConfig = MakerUiConfig(),
    content: @Composable () -> Unit
) {
    val baseGlassTokens = glassTokensFor(themeOption)
    val glassTokens = applyMakerContrast(baseGlassTokens, makerUiConfig.glassContrast)
    val colorScheme = colorSchemeFor(themeOption)
    val baseDensity = LocalDensity.current
    val effectiveDensity = Density(
        density = baseDensity.density,
        fontScale = baseDensity.fontScale * makerUiConfig.fontScale.coerceIn(0.85f, 1.20f)
    )

    CompositionLocalProvider(
        LocalGlassTokens provides glassTokens,
        LocalMakerUiConfig provides makerUiConfig,
        LocalDensity provides effectiveDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
