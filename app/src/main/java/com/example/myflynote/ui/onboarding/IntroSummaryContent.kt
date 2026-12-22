package com.example.myflynote.ui.onboarding

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R
import com.example.myflynote.ui.components.TrustedUsersBadge
import com.example.myflynote.ui.theme.FlyNoteBadgeTitle
import com.example.myflynote.ui.theme.FlyNoteBlue
import com.example.myflynote.ui.theme.FlyNoteIntroBackground
import com.example.myflynote.ui.theme.FlyNoteReviewAuthor
import com.example.myflynote.ui.theme.FlyNoteReviewText
import com.example.myflynote.ui.theme.FlyNoteStarGold
import com.example.myflynote.ui.theme.FlyNoteSurface
import com.example.myflynote.ui.theme.FlyNoteTheme

private data class IntroReviewItem(
    @param:StringRes val quoteRes: Int,
    @param:StringRes val authorRes: Int
)

private val IntroReviews = listOf(
    IntroReviewItem(R.string.intro_review_1_quote, R.string.intro_review_1_author),
    IntroReviewItem(R.string.intro_review_2_quote, R.string.intro_review_2_author),
    IntroReviewItem(R.string.intro_review_3_quote, R.string.intro_review_3_author)
)

@Composable
internal fun IntroSummaryContent(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(top = 48.dp, bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TrustedUsersBadge(
            modifier = Modifier.fillMaxWidth(0.68f),
            countFontSize = 34.sp,
            labelFontSize = 15.sp,
            maxWidth = 260.dp
        )

        Spacer(modifier = Modifier.height(32.dp))

        ReviewCarousel(
            reviews = IntroReviews,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = stringResource(R.string.intro_summary_slogan),
            modifier = Modifier.padding(horizontal = 32.dp),
            color = FlyNoteBlue,
            fontSize = 23.sp,
            lineHeight = 31.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.weight(0.75f))

        Text(
            text = stringResource(R.string.intro_summary_ready),
            color = FlyNoteBadgeTitle,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onStart,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(56.dp),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = FlyNoteBlue,
                contentColor = Color.White
            )
        ) {
            Text(
                text = stringResource(R.string.introduction_start),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ReviewCarousel(
    reviews: List<IntroReviewItem>,
    modifier: Modifier = Modifier
) {
    val startIndex = (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % reviews.size)
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = startIndex)
    val scrollSpeedPxPerSec = with(LocalDensity.current) { 38.dp.toPx() }

    LaunchedEffect(Unit) {
        var lastFrameNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastFrameNanos != 0L) {
                    val deltaSeconds = (frameNanos - lastFrameNanos) / 1_000_000_000f
                    val deltaPx = scrollSpeedPxPerSec * deltaSeconds.coerceAtMost(0.1f)
                    listState.dispatchRawDelta(deltaPx)
                }
                lastFrameNanos = frameNanos
            }
        }
    }

    LazyRow(
        state = listState,
        modifier = modifier,
        userScrollEnabled = false,
        contentPadding = PaddingValues(horizontal = 36.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(count = Int.MAX_VALUE) { index ->
            ReviewCard(review = reviews[index % reviews.size])
        }
    }
}

@Composable
private fun ReviewCard(review: IntroReviewItem) {
    Surface(
        modifier = Modifier
            .width(300.dp)
            .height(142.dp)
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(18.dp),
        color = FlyNoteSurface,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            FiveStarsRow()

            Text(
                text = stringResource(review.quoteRes),
                color = FlyNoteReviewText,
                fontSize = 15.sp,
                lineHeight = 21.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = stringResource(review.authorRes),
                color = FlyNoteReviewAuthor,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun FiveStarsRow() {
    val starSizes = listOf(18.dp, 20.dp, 26.dp, 20.dp, 18.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (starSize in starSizes) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = null,
                tint = FlyNoteStarGold,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Preview(name = "Intro Summary", showBackground = true, showSystemUi = true)
@Composable
private fun IntroSummaryContentPreview() {
    FlyNoteTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlyNoteIntroBackground)
        ) {
            IntroSummaryContent(onStart = {})
        }
    }
}
