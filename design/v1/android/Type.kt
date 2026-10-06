package com.orbo.kids.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.orbo.kids.R

// Add Figtree and Fredoka (Google Fonts, OFL) to res/font, or use downloadable fonts.
val Figtree = FontFamily(
    Font(R.font.figtree_regular, FontWeight.Normal), Font(R.font.figtree_medium, FontWeight.Medium),
    Font(R.font.figtree_semibold, FontWeight.SemiBold), Font(R.font.figtree_bold, FontWeight.Bold),
)
val Fredoka = FontFamily(Font(R.font.fredoka_medium, FontWeight.Medium), Font(R.font.fredoka_semibold, FontWeight.SemiBold))

private fun f(size: Int, w: FontWeight, lh: Int? = null, track: Double = 0.0) = TextStyle(
    fontFamily = Figtree, fontSize = size.sp, fontWeight = w,
    lineHeight = (lh ?: (size * 1.35).toInt()).sp, letterSpacing = track.em,
)

// Parent app (all sp: scales to 200%)
val ParentTypography = Typography(
    headlineSmall = f(28, FontWeight.Bold, 34, -0.01),   // stat value
    titleLarge = f(22, FontWeight.Bold, 28, -0.01),      // app bar title
    titleMedium = f(20, FontWeight.Bold, 26),            // card title / kid name
    titleSmall = f(15, FontWeight.Bold, 20),             // section label
    bodyLarge = f(16, FontWeight.SemiBold, 22),          // strong body / category
    bodyMedium = f(15, FontWeight.Normal, 21),
    bodySmall = f(14, FontWeight.Normal, 19),            // supporting
    labelLarge = f(15, FontWeight.Bold, 20),             // buttons (primary: 17)
    labelMedium = f(13, FontWeight.Normal, 18),          // meta / caption
    labelSmall = f(12, FontWeight.Bold, 16),             // nav label (500 when inactive), badge
)

// Kid side
object KidType {
    val greeting = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 42.sp, lineHeight = 46.sp)
    val appLabel = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 18.sp)
    val caption = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp)
    val stepInCaption = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 27.sp)
    val countdown = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 64.sp)
    val okButton = TextStyle(fontFamily = Fredoka, fontWeight = FontWeight.SemiBold, fontSize = 24.sp)
}
