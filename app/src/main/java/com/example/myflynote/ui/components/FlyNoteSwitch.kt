package com.example.myflynote.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.myflynote.ui.theme.FlyNotePaywallAccent
import com.example.myflynote.ui.theme.FlyNoteTheme
import kotlin.math.roundToInt

@Composable
internal fun FlyNoteSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
    trackWidth: Dp = 52.dp,
    trackHeight: Dp = 30.dp,
    thumbPadding: Dp = 3.dp,
    checkedTrackColor: Color = FlyNotePaywallAccent,
    uncheckedTrackColor: Color = Color(0xFFD8D8D8),
    thumbColor: Color = Color.White,
    animationDurationMillis: Int = 220
) {
    val thumbSize = trackHeight - thumbPadding * 2
    val travelDistance = trackWidth - thumbSize - thumbPadding * 2

    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(
            durationMillis = animationDurationMillis,
            easing = FastOutSlowInEasing
        ),
        label = "flynote_switch_thumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) checkedTrackColor else uncheckedTrackColor,
        animationSpec = tween(
            durationMillis = animationDurationMillis,
            easing = FastOutSlowInEasing
        ),
        label = "flynote_switch_track"
    )

    Box(
        modifier = modifier
            .width(trackWidth)
            .height(trackHeight)
            .clip(CircleShape)
            .background(trackColor)
            .padding(horizontal = thumbPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (travelDistance.toPx() * thumbProgress).roundToInt(),
                        y = 0
                    )
                }
                .size(thumbSize),
            shape = CircleShape,
            color = thumbColor,
            shadowElevation = 2.dp
        ) {}
    }
}

@Preview(showBackground = true)
@Composable
private fun FlyNoteSwitchPreview() {
    FlyNoteTheme {
        Surface {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FlyNoteSwitch(checked = false)
                FlyNoteSwitch(checked = true)
            }
        }
    }
}
