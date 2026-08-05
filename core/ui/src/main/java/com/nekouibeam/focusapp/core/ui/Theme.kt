package com.nekouibeam.focusapp.core.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** 色票與規格出處：UI_DESIGN_SPEC.md §2-§4。Feature 一律經 colorScheme 取色（CONV-005）。 */

val ChildColorScheme = lightColorScheme(
    primary = Color(0xFFF26B4E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFCE3DB),
    onPrimaryContainer = Color(0xFFB4432A),
    secondary = Color(0xFF2FA98C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFF3EC),
    onSecondaryContainer = Color(0xFF0F6E56),
    tertiary = Color(0xFFF5A623),
    tertiaryContainer = Color(0xFFFFF3E0),
    onTertiaryContainer = Color(0xFF8A5A10),
    background = Color(0xFFFFF9F2),
    onBackground = Color(0xFF3D2C29),
    surface = Color.White,
    onSurface = Color(0xFF3D2C29),
    onSurfaceVariant = Color(0xFF8A7A73),
    outline = Color(0xFFE4D8CF),
    error = Color(0xFFD64541),
    onError = Color.White
)

val ParentColorScheme = ChildColorScheme.copy(
    primary = Color(0xFF2FA98C),
    primaryContainer = Color(0xFFDFF3EC),
    onPrimaryContainer = Color(0xFF0F6E56),
    secondary = Color(0xFFF26B4E),
    secondaryContainer = Color(0xFFFCE3DB),
    onSecondaryContainer = Color(0xFFB4432A)
)

val FocusTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium)
)

val FocusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp)
)

/** 規格 §4：主/次按鈕一律全圓（pill, 999dp）。 */
val FocusPillShape: Shape = RoundedCornerShape(percent = 50)

/**
 * 質感改版的延伸色票：漸層按鈕、柔和陰影色調、慶祝光暈。
 * 不更動 ChildColorScheme / ParentColorScheme 既有色號（規格 §2 沿用），只是額外的一層。
 */
data class FocusExtendedColors(
    val gradientTop: Color,
    val gradientBottom: Color,
    val shadowTint: Color,
    val celebration: Color,
    val celebrationContainer: Color
)

private val ChildExtendedColors = FocusExtendedColors(
    gradientTop = Color(0xFFF5836A),
    gradientBottom = Color(0xFFF26B4E),
    shadowTint = Color(0xFFB4432A),
    celebration = Color(0xFFF5A623),
    celebrationContainer = Color(0xFFFFF3E0)
)

private val ParentExtendedColors = FocusExtendedColors(
    gradientTop = Color(0xFF3FBFA0),
    gradientBottom = Color(0xFF2FA98C),
    shadowTint = Color(0xFF0F6E56),
    celebration = Color(0xFFF5A623),
    celebrationContainer = Color(0xFFFFF3E0)
)

val LocalFocusExtendedColors = staticCompositionLocalOf { ChildExtendedColors }

/** 用法同 MaterialTheme.colorScheme：`FocusExtras.colors.gradientTop`。 */
object FocusExtras {
    val colors: FocusExtendedColors
        @Composable get() = LocalFocusExtendedColors.current
}

/** isParentMode = true 時切換至家長配色（湖水綠主導）。 */
@Composable
fun FocusAppTheme(
    isParentMode: Boolean = false,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalFocusExtendedColors provides if (isParentMode) ParentExtendedColors else ChildExtendedColors
    ) {
        MaterialTheme(
            colorScheme = if (isParentMode) ParentColorScheme else ChildColorScheme,
            typography = FocusTypography,
            shapes = FocusShapes,
            content = content
        )
    }
}
