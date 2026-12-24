package com.example.myflynote.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNoteBadgeSubtitle
import com.example.myflynote.ui.theme.FlyNoteBadgeTitle
import com.example.myflynote.ui.theme.FlyNoteTheme

@Composable
internal fun TrustedUsersBadge(
    modifier: Modifier = Modifier,
    topLabelText: String? = null,
    topLabelFontSize: TextUnit = 12.sp,
    countFontSize: TextUnit = 22.sp,
    labelFontSize: TextUnit = countFontSize * 0.5f,
    maxWidth: Dp = 220.dp,
    countText: String = stringResource(R.string.trusted_users_count),
    labelText: String = stringResource(R.string.trusted_users_label),
    countColor: Color = FlyNoteBadgeTitle,
    labelColor: Color = FlyNoteBadgeSubtitle,
    labelFontWeight: FontWeight = FontWeight.Medium,
    labelLetterSpacing: TextUnit = TextUnit.Unspecified
) {
    val laurelPainter = painterResource(R.drawable.ic_laurel_left)

    Row(
        modifier = modifier.widthIn(max = maxWidth),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = laurelPainter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .weight(0.18f)
                .aspectRatio(34f / 76f)
        )

        Column(
            modifier = Modifier
                .weight(0.64f)
                .padding(horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (topLabelText != null) {
                Text(
                    text = topLabelText,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        color = labelColor,
                        fontSize = topLabelFontSize,
                        fontWeight = labelFontWeight,
                        letterSpacing = labelLetterSpacing,
                        fontFamily = FontFamily.SansSerif,
                        textAlign = TextAlign.Center,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                )
            }
            Text(
                text = countText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    color = countColor,
                    fontSize = countFontSize,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
            Text(
                text = labelText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                style = TextStyle(
                    color = labelColor,
                    fontSize = labelFontSize,
                    lineHeight = labelFontSize * 1.25f,
                    fontWeight = labelFontWeight,
                    letterSpacing = labelLetterSpacing,
                    fontFamily = FontFamily.SansSerif,
                    textAlign = TextAlign.Center,
                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                )
            )
        }

        Image(
            painter = laurelPainter,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .weight(0.18f)
                .aspectRatio(34f / 76f)
                .scale(scaleX = -1f, scaleY = 1f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TrustedUsersBadgePreview() {
    FlyNoteTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrustedUsersBadge(modifier = Modifier.weight(1f))
                TrustedUsersBadge(modifier = Modifier.weight(1f))
            }
        }
    }
}
