// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagikura.intro

import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import app.nagikura.design.KakehashiBase
import app.nagikura.design.NkSpacing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import app.nagikura.R
import app.nagikura.design.LocalNkTokens
import kotlinx.coroutines.delay

/** Whether the intro should show: first launch only, unless replayed from About. */
fun shouldShowIntro(introSeen: Boolean, replayRequested: Boolean): Boolean =
    replayRequested || !introSeen

@Composable
fun IntroScreen(onFinished: () -> Unit) {
    val tokens = LocalNkTokens.current
    val context = LocalContext.current
    val animationsOff = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f,
        ) == 0f
    }
    var visible by remember { mutableStateOf(animationsOff) }
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = if (animationsOff) 0 else 360),
        label = "introFade",
    )
    LaunchedEffect(Unit) {
        visible = true
        delay(1150)
        onFinished()
    }
    // The ivory calligraphy uses a dark panel in all themes.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .clickable { onFinished() }
            .testTag("intro_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .widthIn(max = 296.dp)
                .padding(horizontal = NkSpacing.screenHorizontal.dp)
                .alpha(alpha)
                .clip(RoundedCornerShape(NkSpacing.cardRadius.dp))
                .background(tokens.surface)
                .padding(NkSpacing.screenHorizontal.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(NkSpacing.buttonRadius.dp))
                    .background(KakehashiBase.background)
                    .padding(12.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_nagikura_calligraphy),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge,
                color = tokens.textPrimary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_tagline),
                color = tokens.textSecondary,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.intro_skip_hint),
                style = MaterialTheme.typography.bodySmall,
                color = tokens.textMuted,
            )
        }
    }
}
