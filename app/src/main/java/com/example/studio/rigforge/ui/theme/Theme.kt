package com.example.studio.rigforge.ui.theme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RigForgeColorScheme = darkColorScheme(
    primary = BoneCyan,
    onPrimary = StudioObsidian,
    primaryContainer = BoneCyanDark,
    onPrimaryContainer = BoneCyanSoft,
    secondary = PartAmber,
    onSecondary = StudioObsidian,
    secondaryContainer = PartAmberDark,
    onSecondaryContainer = PartAmberSoft,
    tertiary = StatusEmerald,
    onTertiary = StudioObsidian,
    tertiaryContainer = StatusEmeraldDark,
    onTertiaryContainer = StatusEmerald,
    error = StatusCoral,
    onError = StudioTextPrimary,
    errorContainer = StatusCoralDark,
    onErrorContainer = StatusCoral,
    background = StudioObsidian,
    onBackground = StudioTextPrimary,
    surface = StudioSurface,
    onSurface = StudioTextPrimary,
    surfaceVariant = StudioSurfaceElevated,
    onSurfaceVariant = StudioTextSecondary,
    surfaceContainerLowest = StudioObsidian,
    surfaceContainerLow = StudioSurface,
    surfaceContainer = StudioSurfaceElevated,
    surfaceContainerHigh = StudioSurfaceHigh,
    surfaceContainerHighest = StudioOutline,
    outline = StudioOutline,
    outlineVariant = StudioOutlineSubtle,
)

private val RigForgeShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun RigForgeTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RigForgeColorScheme,
        typography = StudioTypography,
        shapes = RigForgeShapes,
        content = content,
    )
}
