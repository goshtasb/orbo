package com.orbo.features.handoff.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.orbo.R
import com.orbo.shared.orbo.Orbo
import com.orbo.shared.orbo.OrboState
import com.orbo.shared.theme.Fredoka
import com.orbo.shared.theme.KidType
import com.orbo.shared.theme.OrboThemeExt
import com.orbo.shared.theme.Size

/** H1 countdown: kid background, Orbo waving at 180 dp, 112 dp yellow disc with 3 → 2 → 1, footer line. */
@Composable
fun CountdownScreen(nickname: String, number: Int, modifier: Modifier = Modifier) {
    val kid = OrboThemeExt.colors
    Box(modifier.fillMaxSize().background(kid.kidBackground)) {
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            Orbo(OrboState.Waving, Size.orboStepIn, contentDescription = stringResource(R.string.a11y_orbo_waving))
            Spacer(Modifier.height(40.dp))
            Box(
                Modifier.size(Size.countdownDisc).background(MaterialTheme.colorScheme.primary, CircleShape)
                    .semantics { liveRegion = LiveRegionMode.Polite },
                contentAlignment = Alignment.Center,
            ) {
                Text(number.toString(), style = KidType.countdown, color = MaterialTheme.colorScheme.onPrimary)
            }
        }
        Text(
            stringResource(R.string.h1_handing, nickname),
            Modifier.align(Alignment.BottomCenter).padding(bottom = 56.dp),
            color = kid.kidOnBackgroundVariant,
            fontFamily = Fredoka, fontWeight = FontWeight.Medium, fontSize = 16.sp,
        )
    }
}
