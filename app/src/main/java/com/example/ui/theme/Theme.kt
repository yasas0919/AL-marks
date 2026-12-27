package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class SubjectPalette(
    val isDark: Boolean,
    val physics: Color,
    val physicsContainer: Color,
    val chemistry: Color,
    val chemistryContainer: Color,
    val maths: Color,
    val mathsContainer: Color,
    val applied: Color,
    val appliedContainer: Color,
    val essayAccent: Color,
    val gradeA: Color,
    val gradeB: Color,
    val gradeC: Color,
    val gradeS: Color,
    val gradeF: Color,
    val heatEmpty: Color,
    val heat1: Color,
    val heat2: Color,
    val heat3: Color,
    val heat4: Color,
    val subtleBorder: Color,
)

private val LightSubjectPalette = SubjectPalette(
    isDark = false,
    physics = PhysicsLight,
    physicsContainer = PhysicsContainerLight,
    chemistry = ChemistryLight,
    chemistryContainer = ChemistryContainerLight,
    maths = MathsLight,
    mathsContainer = MathsContainerLight,
    applied = AppliedLight,
    appliedContainer = AppliedContainerLight,
    essayAccent = EssayAccentLight,
    gradeA = GradeALight,
    gradeB = GradeBLight,
    gradeC = GradeCLight,
    gradeS = GradeSLight,
    gradeF = GradeFLight,
    heatEmpty = HeatEmptyLight,
    heat1 = HeatLevel1Light,
    heat2 = HeatLevel2Light,
    heat3 = HeatLevel3Light,
    heat4 = HeatLevel4Light,
    subtleBorder = LightOutlineVariant,
)

private val DarkSubjectPalette = SubjectPalette(
    isDark = true,
    physics = PhysicsDark,
    physicsContainer = PhysicsContainerDark,
    chemistry = ChemistryDark,
    chemistryContainer = ChemistryContainerDark,
    maths = MathsDark,
    mathsContainer = MathsContainerDark,
    applied = AppliedDark,
    appliedContainer = AppliedContainerDark,
    essayAccent = EssayAccentDark,
    gradeA = GradeADark,
    gradeB = GradeBDark,
    gradeC = GradeCDark,
    gradeS = GradeSDark,
    gradeF = GradeFDark,
    heatEmpty = HeatEmptyDark,
    heat1 = HeatLevel1Dark,
    heat2 = HeatLevel2Dark,
    heat3 = HeatLevel3Dark,
    heat4 = HeatLevel4Dark,
    subtleBorder = DarkOutlineVariant,
)

val LocalSubjectPalette = staticCompositionLocalOf { LightSubjectPalette }

private val AlLightColorScheme = lightColorScheme(
    primary = PrimaryLight,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryContainerLight,
    onPrimaryContainer = PhysicsContainerDark,
    secondary = ChemistryLight,
    onSecondary = Color.White,
    secondaryContainer = ChemistryContainerLight,
    onSecondaryContainer = ChemistryContainerDark,
    tertiary = MathsLight,
    onTertiary = Color.White,
    tertiaryContainer = MathsContainerLight,
    onTertiaryContainer = MathsContainerDark,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFCBD5E1),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = GradeFLight,
    onError = Color.White,
)

private val AlDarkColorScheme = darkColorScheme(
    primary = PrimaryDark,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = ChemistryDark,
    onSecondary = Color(0xFF022C22),
    secondaryContainer = ChemistryContainerDark,
    onSecondaryContainer = Color(0xFFD1FAE5),
    tertiary = MathsDark,
    onTertiary = Color(0xFF1E1B4B),
    tertiaryContainer = MathsContainerDark,
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFF475569),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = GradeFDark,
    onError = Color(0xFF450A0A),
)

val AlMarksShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun AlMarksTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) AlDarkColorScheme else AlLightColorScheme
    val subjectPalette = if (darkTheme) DarkSubjectPalette else LightSubjectPalette

    CompositionLocalProvider(LocalSubjectPalette provides subjectPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AlMarksTypography,
            shapes = AlMarksShapes,
            content = content,
        )
    }
}
