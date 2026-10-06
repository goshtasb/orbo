// Adapted from design/v1/android/Type.kt (approved Round 1, ADR-008). Figtree and Fredoka are variable fonts
// (SIL OFL 1.1, license texts in android/app/third-party-licenses/); Compose selects the weight axis per Font.
package com.orbo.shared.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.orbo.R

val Figtree = FontFamily(
    Font(R.font.figtree_variable, FontWeight.Normal),
    Font(R.font.figtree_variable, FontWeight.Medium),
    Font(R.font.figtree_variable, FontWeight.SemiBold),
    Font(R.font.figtree_variable, FontWeight.Bold),
)
val Fredoka = FontFamily(
    Font(R.font.fredoka_variable, FontWeight.Medium),
    Font(R.font.fredoka_variable, FontWeight.SemiBold),
)

private fun parentStyle(size: Int, weight: FontWeight, lineHeight: Int? = null, tracking: Double = 0.0) = TextStyle(
    fontFamily = Figtree, fontSize = size.sp, fontWeight = weight,
    lineHeight = (lineHeight ?: (size * 1.35).toInt()).sp, letterSpacing = tracking.em,
)

/** Parent app type scale (all sp: scales to 200%, nfr.md). */
val ParentTypography = Typography(
    headlineSmall = parentStyle(28, FontWeight.Bold, 34, -0.01), // stat value
    titleLarge = parentStyle(22, FontWeight.Bold, 28, -0.01), // app bar title
    titleMedium = parentStyle(20, FontWeight.Bold, 26), // card title / kid name
    titleSmall = parentStyle(15, FontWeight.Bold, 20), // section label
    bodyLarge = parentStyle(16, FontWeight.SemiBold, 22), // strong body / category
    bodyMedium = parentStyle(15, FontWeight.Normal, 21),
    bodySmall = parentStyle(14, FontWeight.Normal, 19), // supporting
    labelLarge = parentStyle(15, FontWeight.Bold, 20), // buttons (primary: 17)
    labelMedium = parentStyle(13, FontWeight.Normal, 18), // meta / caption
    labelSmall = parentStyle(12, FontWeight.Bold, 16), // nav label (500 when inactive), badge
)

/** Kid-side styles (Fredoka): no small text, no reading required for 4–7. */
object KidType {
    val greeting = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 42.sp, lineHeight = 46.sp)
    val appLabel = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 18.sp)
    val caption = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp)
    val stepInCaption = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 27.sp)
    val countdown = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 64.sp)
    val okButton = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 24.sp)
}
