package com.example.myflynote.ui.splash

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myflynote.R
import com.example.myflynote.ui.components.FlyNoteLogo
import com.example.myflynote.ui.components.TrustedUsersBadge
import com.example.myflynote.ui.theme.FlyNoteBlue
import com.example.myflynote.ui.theme.FlyNoteCompanyNameTextStyle
import com.example.myflynote.ui.theme.FlyNoteProgressTrack
import com.example.myflynote.ui.theme.FlyNoteTheme

@Composable
internal fun SplashScreen(
    startedAtMillis: Long,
    showAdNotice: Boolean = false,
    onFinished: () -> Unit = {}
) {
    var elapsedMillis by remember(startedAtMillis) {
        mutableLongStateOf(SystemClock.elapsedRealtime() - startedAtMillis)
    }

    LaunchedEffect(startedAtMillis) {
        while (elapsedMillis < SPLASH_PROGRESS_DURATION_MS) {
            withFrameNanos {
                elapsedMillis = SystemClock.elapsedRealtime() - startedAtMillis
            }
        }
        onFinished()
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row() {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = stringResource(R.string.from))
                    Text(
                        text = stringResource(R.string.company),
                        style = FlyNoteCompanyNameTextStyle
                    )
                }
            }

            Row() {
                FlyNoteLogo()
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(30.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TrustedUsersBadge(modifier = Modifier.weight(1f))
                    TrustedUsersBadge(
                        modifier = Modifier.weight(1f),
                        countText = stringResource(R.string.created_note_count),
                        labelText = stringResource(R.string.created_note_label)
                    )
                }

                LinearProgressIndicator(
                    progress = {
                        (elapsedMillis.toFloat() / SPLASH_PROGRESS_DURATION_MS).coerceIn(
                            0f,
                            1f
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .height(8.dp),
                    color = FlyNoteBlue,
                    trackColor = FlyNoteProgressTrack,
                    strokeCap = StrokeCap.Round
                )

                Text(
                    text = stringResource(R.string.splash_ad_notice),
                    modifier = Modifier.alpha(if (showAdNotice) 1f else 0f),
                    style = MaterialTheme.typography.bodySmall
                )
            }

        }
    }
}

@Preview(name = "Splash - Default", showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenPreview() {
    FlyNoteTheme {
        SplashScreen(
            startedAtMillis = SystemClock.elapsedRealtime() - SPLASH_PROGRESS_DURATION_MS / 2,
            showAdNotice = false
        )
    }
}

@Preview(name = "Splash - Ad Notice", showBackground = true, showSystemUi = true)
@Composable
private fun SplashScreenAdNoticePreview() {
    FlyNoteTheme {
        SplashScreen(
            startedAtMillis = SystemClock.elapsedRealtime() - SPLASH_PROGRESS_DURATION_MS / 2,
            showAdNotice = true
        )
    }
}