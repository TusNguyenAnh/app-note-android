package com.example.myflynote.ui.paywall

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myflynote.R
import com.example.myflynote.ui.components.FlyNoteSwitch
import com.example.myflynote.ui.components.TrustedUsersBadge
import com.example.myflynote.ui.components.UnderlinedText
import com.example.myflynote.ui.theme.FlyNotePaywallAccent
import com.example.myflynote.ui.theme.FlyNotePaywallGreen
import com.example.myflynote.ui.theme.FlyNotePaywallMuted
import com.example.myflynote.ui.theme.FlyNotePaywallText
import com.example.myflynote.ui.theme.FlyNoteSurface
import com.example.myflynote.ui.theme.FlyNoteTheme
import com.example.myflynote.ui.theme.PaywallBgBottom
import com.example.myflynote.ui.theme.PaywallBgTop
import com.example.myflynote.ui.theme.PaywallCardBorder
import com.example.myflynote.ui.theme.PaywallCloseBg
import com.example.myflynote.ui.theme.PaywallSheetContentBg
import com.example.myflynote.ui.theme.PaywallSheetTabBg

@Composable
internal fun PaywallScreen(
    uiState: PaywallUiState,
    onTrialChange: (Boolean) -> Unit,
    onPurchaseClick: () -> Unit,
    onLegalClick: () -> Unit,
    onCloseDialog: () -> Unit,
    onOpenLegalUrl: () -> Unit,
    onClose: () -> Unit
) {
    val trialEnabled = uiState.trialEnabled
    val weeklyPrice = stringResource(R.string.paywall_weekly_price)
    val listState = rememberLazyListState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(PaywallBgTop, PaywallBgBottom)
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp)
        ) {
            CircularCloseButton(
                onClick = onClose,
                enabled = uiState.canClosePaywall,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 8.dp)
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item(key = "hero") {
                    PaywallHeroSection()
                }
                item(key = "plans") {
                    PaywallPlanSection(
                        trialEnabled = trialEnabled,
                        enabled = uiState.canClosePaywall,
                        onTrialChange = onTrialChange
                    )
                }
            }

            if (listState.canScrollForward) {
                HorizontalDivider(color = PaywallCardBorder)
            }

            PaywallBottomBar(
                trialEnabled = trialEnabled,
                isPurchaseBusy = uiState.isPurchaseBusy,
                onPurchaseClick = onPurchaseClick,
                onLegalClick = onLegalClick
            )
        }
    }

    if (uiState.showPaymentDialog) {
        GooglePlayPaymentSheet(
            summary = stringResource(uiState.paymentSummaryRes, weeklyPrice),
            onClose = onCloseDialog
        )
    }

    if (uiState.showLegalSheet) {
        LegalSheet(
            onOpenLegalUrl = onOpenLegalUrl,
            onClose = onCloseDialog
        )
    }
}

@Composable
private fun PaywallHeroSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TrustedUsersBadge(
            modifier = Modifier.fillMaxWidth(0.78f),
            topLabelText = stringResource(R.string.paywall_trusted_by),
            countFontSize = 50.sp,
            labelFontSize = 13.sp,
            maxWidth = 300.dp,
            labelText = stringResource(R.string.paywall_users_label),
            countColor = FlyNotePaywallText,
            labelColor = FlyNotePaywallMuted,
            labelFontWeight = FontWeight.Bold,
            labelLetterSpacing = 0.8.sp
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Spacer(modifier = Modifier.height(18.dp))
            PaywallStatsRow()
        }
    }
}

@Composable
private fun PaywallPlanSection(
    trialEnabled: Boolean,
    enabled: Boolean,
    onTrialChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 24.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PaywallHeadline()

        Spacer(modifier = Modifier.height(22.dp))

        TrialSwitchCard(
            trialEnabled = trialEnabled,
            enabled = enabled,
            onTrialChange = onTrialChange
        )

        Spacer(modifier = Modifier.height(12.dp))

        WeeklyPlanCard(trialEnabled = trialEnabled)
    }
}

@Composable
private fun PaywallBottomBar(
    trialEnabled: Boolean,
    isPurchaseBusy: Boolean,
    onPurchaseClick: () -> Unit,
    onLegalClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PaywallTrustRow(trialEnabled = trialEnabled)

        Spacer(modifier = Modifier.height(6.dp))

        ShimmerPaywallButton(
            text = stringResource(
                if (trialEnabled) R.string.paywall_trial_switch else R.string.paywall_continue
            ),
            isLoading = isPurchaseBusy,
            onClick = onPurchaseClick
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = stringResource(R.string.paywall_auto_renew_note),
            color = FlyNotePaywallMuted,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.paywall_legal_link),
            color = FlyNotePaywallMuted,
            fontSize = 13.sp,
            textDecoration = TextDecoration.Underline,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(enabled = !isPurchaseBusy, onClick = onLegalClick)
                .padding(horizontal = 3.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun PaywallStatsRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PaywallStatCard(
            value = stringResource(R.string.paywall_stat_notes_count),
            label = stringResource(R.string.paywall_stat_notes_label),
            modifier = Modifier.weight(1f)
        )
        PaywallStatCard(
            value = stringResource(R.string.paywall_stat_years_count),
            label = stringResource(R.string.paywall_stat_years_label),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PaywallStatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = FlyNoteSurface,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                color = FlyNotePaywallText,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                color = FlyNotePaywallMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun PaywallHeadline() {
    val headLine = buildAnnotatedString {
        append(stringResource(R.string.paywall_headline_prefix))
        append(" ")
        withStyle(SpanStyle(color = FlyNotePaywallAccent)) {
            append(stringResource(R.string.paywall_headline_highlight))
        }
        append(" ")
        append(stringResource(R.string.paywall_headline_suffix))
    }

    val subheadlinePrefix = stringResource(R.string.paywall_subheadline_prefix)
    val subheadlineEmphasis = stringResource(R.string.paywall_subheadline_emphasis)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = headLine,
            color = FlyNotePaywallText,
            fontSize = 26.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        UnderlinedText(
            text = "$subheadlinePrefix $subheadlineEmphasis.",
            underlinedText = subheadlineEmphasis,
            textColor = FlyNotePaywallText,
            fontSize = 26.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center,
            underlineColor = FlyNotePaywallAccent,
            underlineWidth = 3.5.dp
        )
    }
}

@Composable
private fun TrialSwitchCard(
    trialEnabled: Boolean,
    enabled: Boolean,
    onTrialChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = FlyNoteSurface,
        border = BorderStroke(1.dp, PaywallCardBorder)
    ) {
        Row(
            modifier = Modifier
                .toggleable(
                    value = trialEnabled,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onTrialChange
                )
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Top
            ) {
                Text(
                    text = stringResource(R.string.paywall_unsure_title),
                    color = FlyNotePaywallText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 15.sp
                )
                Text(
                    text = stringResource(R.string.paywall_unsure_subtitle),
                    color = FlyNotePaywallMuted,
                    fontSize = 13.sp,
                    lineHeight = 13.sp
                )
            }
            FlyNoteSwitch(checked = trialEnabled)
        }
    }
}

@Composable
private fun WeeklyPlanCard(trialEnabled: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = FlyNoteSurface,
        border = BorderStroke(1.5.dp, FlyNotePaywallAccent)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.paywall_plan),
                    color = FlyNotePaywallText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(
                        if (trialEnabled) R.string.paywall_trial_price else R.string.paywall_weekly_price_only
                    ),
                    color = FlyNotePaywallText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = stringResource(
                        if (trialEnabled) R.string.paywall_trial_duration else R.string.paywall_cancel_anytime
                    ),
                    modifier = Modifier.weight(0.5f),
                    color = FlyNotePaywallMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    letterSpacing = 0.02.sp
                )
                Text(
                    text = stringResource(
                        if (trialEnabled) R.string.paywall_price_after_trial else R.string.paywall_per_week
                    ),
                    modifier = Modifier.weight(0.5f),
                    color = FlyNotePaywallMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    textAlign = TextAlign.End,
                    minLines = 2,
                    maxLines = 2,
                    letterSpacing = 0.02.sp
                )
            }
        }
    }
}

@Composable
private fun PaywallTrustRow(trialEnabled: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_shield_check),
            contentDescription = null,
            tint = FlyNotePaywallGreen,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = stringResource(
                if (trialEnabled) R.string.paywall_no_commitment else R.string.paywall_secure_google_play
            ),
            color = FlyNotePaywallGreen,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ShimmerPaywallButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "paywall_cta_shimmer")
    val shimmerFraction by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2_400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = CircleShape,
        color = if (isLoading) FlyNotePaywallAccent.copy(alpha = 0.65f) else FlyNotePaywallAccent,
        shadowElevation = if (isLoading) 0.dp else 4.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(enabled = !isLoading, role = Role.Button, onClick = onClick)
                .drawBehind {
                    if (!isLoading) {
                        val bandWidth = size.width * 0.36f
                        val startX = size.width * shimmerFraction - bandWidth
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.28f),
                                    Color.Transparent
                                ),
                                start = Offset(startX, 0f),
                                end = Offset(startX + bandWidth, size.height)
                            )
                        )
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = stringResource(R.string.paywall_opening_google_play),
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegalSheet(
    onOpenLegalUrl: () -> Unit,
    onClose: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = PaywallBgBottom,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    modifier = Modifier.align(Alignment.Center),
                    shape = CircleShape,
                    color = PaywallSheetTabBg
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val linkModifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenLegalUrl)
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                        UnderlinedText(
                            text = stringResource(R.string.paywall_terms),
                            modifier = linkModifier,
                            textColor = FlyNotePaywallText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            underlineColor = FlyNotePaywallText,
                            underlineWidth = 1.2.dp,
                            underlineOffsetY = 0.dp
                        )
                        UnderlinedText(
                            text = stringResource(R.string.paywall_privacy),
                            modifier = linkModifier,
                            textColor = FlyNotePaywallText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            underlineColor = FlyNotePaywallText,
                            underlineWidth = 1.2.dp,
                            underlineOffsetY = 0.dp
                        )
                    }
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(32.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.close),
                        tint = FlyNotePaywallText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                shape = RoundedCornerShape(16.dp),
                color = PaywallSheetContentBg
            ) {
                Text(
                    text = stringResource(R.string.paywall_terms_text),
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF4A3A2E),
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    letterSpacing = 0.02.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun CircularCloseButton(
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(32.dp),
        shape = CircleShape,
        color = PaywallCloseBg
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.close),
                tint = FlyNotePaywallText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Preview(name = "Paywall - Trial ON", showBackground = true, showSystemUi = true)
@Composable
private fun PaywallTrialOnPreview() {
    FlyNoteTheme {
        PaywallScreen(
            uiState = PaywallUiState(trialEnabled = true),
            onTrialChange = {},
            onPurchaseClick = {},
            onLegalClick = {},
            onCloseDialog = {},
            onOpenLegalUrl = {},
            onClose = {}
        )
    }
}

@Preview(name = "Paywall - Trial OFF", showBackground = true, showSystemUi = true)
@Composable
private fun PaywallTrialOffPreview() {
    FlyNoteTheme {
        PaywallScreen(
            uiState = PaywallUiState(trialEnabled = false),
            onTrialChange = {},
            onPurchaseClick = {},
            onLegalClick = {},
            onCloseDialog = {},
            onOpenLegalUrl = {},
            onClose = {}
        )
    }
}
