// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import android.provider.Settings
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.design.KakehashiBase
import app.nagikura.design.LocalNkTokens
import app.nagikura.design.NkSpacing
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(onFinished: () -> Unit) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    val reducedMotion = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    val finished = rememberUpdatedState(onFinished)
    val ink = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            ink.animateTo(1f, tween(durationMillis = 2550, easing = LinearEasing))
        }
        delay(if (reducedMotion) 750L else 450L)
        finished.value()
    }
    val skip = stringResource(R.string.intro_skip_hint)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .clickable(onClickLabel = skip, onClick = onFinished)
            .testTag("intro_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.widthIn(max = 320.dp)
                .padding(horizontal = NkSpacing.screenHorizontal.dp),
        ) {
            Box(
                Modifier.clip(RoundedCornerShape(NkSpacing.cardRadius.dp))
                    .background(KakehashiBase.background)
                    .padding(14.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_nagikura_calligraphy),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth()
                        .aspectRatio(360f / 218.37f)
                        .brushReveal { ink.value }
                        .testTag("calligraphy_ink"),
                )
            }
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = tokens.textPrimary,
            )
            Text(
                text = skip,
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textSecondary,
                textAlign = TextAlign.Center,
            )
        }
    }
}
