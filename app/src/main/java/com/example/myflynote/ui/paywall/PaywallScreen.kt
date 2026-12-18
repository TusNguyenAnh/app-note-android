package com.example.myflynote.ui.paywall

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNotePaywallAccent
import com.example.myflynote.ui.theme.FlyNotePaywallBackground

@Composable
internal fun PaywallScreen(
    trialEnabled: Boolean,
    dialog: PaywallDialog?,
    onTrialChange: (Boolean) -> Unit,
    onOpenDialog: (PaywallDialog) -> Unit,
    onCloseDialog: () -> Unit,
    onClose: () -> Unit
) {
    val weeklyPrice = stringResource(R.string.paywall_weekly_price)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = FlyNotePaywallBackground,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
            ) {
                CloseButton(onClick = onClose, modifier = Modifier.align(Alignment.End))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp, Alignment.CenterVertically),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.paywall_title),
                        style = MaterialTheme.typography.headlineLarge,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.paywall_description),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Row(
                            modifier = Modifier
                                .toggleable(
                                    value = trialEnabled,
                                    role = Role.Switch,
                                    onValueChange = onTrialChange
                                )
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.paywall_trial_switch),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = stringResource(R.string.paywall_trial_duration),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            Switch(
                                checked = trialEnabled,
                                onCheckedChange = null,
                                colors = SwitchDefaults.colors(checkedTrackColor = FlyNotePaywallAccent)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, FlyNotePaywallAccent)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                stringResource(R.string.paywall_plan),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (trialEnabled) stringResource(R.string.paywall_trial_price) else weeklyPrice,
                                color = FlyNotePaywallAccent,
                                style = MaterialTheme.typography.headlineSmall
                            )
                            if (trialEnabled) {
                                Text(
                                    text = stringResource(
                                        R.string.paywall_price_after_trial,
                                        weeklyPrice
                                    ),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onOpenDialog(PaywallDialog.PAYMENT) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FlyNotePaywallAccent,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(stringResource(if (trialEnabled) R.string.paywall_trial_switch else R.string.paywall_continue))
                    }
                    TextButton(onClick = { onOpenDialog(PaywallDialog.LEGAL) }) {
                        Text(
                            stringResource(R.string.paywall_legal_link),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    when (dialog) {
        PaywallDialog.PAYMENT -> {
            AlertDialog(
                onDismissRequest = onCloseDialog,
                title = { Text(stringResource(R.string.payment_title)) },
                text = {
                    val summary =
                        if (trialEnabled) R.string.payment_trial_summary else R.string.payment_weekly_summary
                    Text(stringResource(summary, weeklyPrice))
                },
                confirmButton = {
                    TextButton(onClick = onCloseDialog) {
                        Text(stringResource(R.string.close))
                    }
                }
            )
        }

        PaywallDialog.LEGAL -> LegalSheet(onClose = onCloseDialog)
        null -> Unit
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegalSheet(onClose: () -> Unit) {
    var selectedTab by rememberSaveable { mutableStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            CloseButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 12.dp)
            )
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(stringResource(R.string.paywall_terms)) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(stringResource(R.string.paywall_privacy)) }
                )
            }
            Text(
                text = stringResource(if (selectedTab == 0) R.string.paywall_terms_text else R.string.paywall_privacy_text),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun CloseButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close)
        )
    }
}
