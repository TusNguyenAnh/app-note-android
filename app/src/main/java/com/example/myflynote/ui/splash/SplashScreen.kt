package com.example.myflynote.ui.splash

import android.os.SystemClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.myflynote.R
import com.example.myflynote.ui.components.FlyNoteLogo
import com.example.myflynote.ui.navigation.SPLASH_PROGRESS_DURATION_MS
import com.example.myflynote.ui.theme.FlyNoteProgressTrack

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

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FlyNoteLogo()
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium
            )
            LinearProgressIndicator(
                progress = {
                    (elapsedMillis.toFloat() / SPLASH_PROGRESS_DURATION_MS).coerceIn(
                        0f,
                        1f
                    )
                },
                modifier = Modifier
                    .width(240.dp)
                    .height(8.dp),
                color = MaterialTheme.colorScheme.primary,
                trackColor = FlyNoteProgressTrack,
                strokeCap = StrokeCap.Round
            )
            if (showAdNotice) {
                Text(
                    text = stringResource(R.string.splash_ad_notice),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
