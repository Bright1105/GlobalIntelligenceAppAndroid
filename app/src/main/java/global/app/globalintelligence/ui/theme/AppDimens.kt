package global.app.globalintelligence.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


/**
 * Modern Dimension system for GlobalIntelligence.
 * Categorized by use-case rather than just raw numbers.
 */
object AppDimens {

    // --- Standard Spacing & Padding ---
    val paddingNone = 0.dp
    val paddingTiny = 4.dp        // dp_4
    val paddingSmall = 8.dp       // dp_8
    val paddingMedium = 16.dp     // dp_16
    val paddingLarge = 24.dp      // dp_24
    val paddingExtraLarge = 32.dp // dp_32

    // --- Specific Components ---
    val iconTiny = 16.dp
    val iconSmall = 24.dp
    val iconMedium = 32.dp        // Replaces dp_30 for standard icons
    val iconLarge = 48.dp

    val buttonHeight = 56.dp
    val cardCornerRadius = 12.dp
    val cardElevation = 4.dp
    val borderThin = 1.dp         // Replaces dp_1

    // --- Layout & Containers ---
    val layoutSmall = 100.dp      // dp_100
    val layoutMedium = 200.dp     // dp_200
    val layoutLarge = 300.dp      // dp_300
    val layoutExtraLarge = 450.dp // dp_450
    val layoutHuge = 600.dp       // dp_600

    // --- Legacy Scale (For quick conversion of your existing XML) ---
    val dp_1 = 1.dp
    val dp_3 = 3.dp
    val dp_5 = 5.dp
    val dp_10 = 10.dp
    val dp_25 = 25.dp
    val dp_30 = 30.dp
    val dp_50 = 50.dp
    val dp_150 = 150.dp
    val dp_250 = 250.dp
    val dp_350 = 350.dp
    val dp_400 = 400.dp
    val dp_500 = 500.dp
    val dp_550 = 550.dp
    val dp_300 = 300.dp
    val dp_100 = 100.dp
}

val gradient = Brush.horizontalGradient(
    colors = listOf(
        Color(0xFF4A5DFF), // blue-purple
        Color(0xFF8A3FFC), // purple
        Color(0xFFFF0066)  // pink
    )
)