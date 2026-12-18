package com.example.myflynote.ui.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNoteHomeBlue
import com.example.myflynote.ui.theme.FlyNoteHomeNoteAccent
import com.example.myflynote.ui.theme.FlyNoteHomeNoteBackground
import com.example.myflynote.ui.home.HomeCreateCard

@Composable
internal fun HomeScreen(
    activeAction: HomeAction?,
    showBanner: Boolean,
    onAction: (HomeAction) -> Unit,
    onCloseDialog: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeToolbar(onAction = onAction)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .widthIn(max = 640.dp)
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeGroups(onAction = onAction)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HomeCreateCard(
                            action = HomeAction.CREATE_NOTE,
                            icon = Icons.Filled.Create,
                            background = FlyNoteHomeNoteBackground,
                            accent = FlyNoteHomeNoteAccent,
                            onAction = onAction,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        HomeCreateCard(
                            action = HomeAction.CREATE_CHECKLIST,
                            icon = Icons.AutoMirrored.Filled.List,
                            background = MaterialTheme.colorScheme.background,
                            accent = FlyNoteHomeBlue,
                            onAction = onAction,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    Text(
                        text = stringResource(R.string.home_empty),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                FloatingActionButton(
                    onClick = { onAction(HomeAction.CREATE_NEW) },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = FlyNoteHomeBlue,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        Icons.Filled.Add,
                        contentDescription = stringResource(HomeAction.CREATE_NEW.titleRes)
                    )
                }
            }

            if (showBanner) {
                HomeAdBanner(onInstall = { onAction(HomeAction.INSTALL) })
            }
        }
    }

    if (activeAction != null) {
        AlertDialog(
            onDismissRequest = onCloseDialog,
            title = { Text(stringResource(activeAction.titleRes)) },
            confirmButton = {
                TextButton(onClick = onCloseDialog) {
                    Text(stringResource(R.string.close))
                }
            }
        )
    }
}

@Composable
private fun HomeGroups(onAction: (HomeAction) -> Unit) {
    val groups = listOf(HomeAction.ALL, HomeAction.WORK, HomeAction.PERSONAL)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (group in groups) {
            FilterChip(
                selected = group == HomeAction.ALL,
                onClick = { onAction(group) },
                label = { Text(stringResource(group.titleRes)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = FlyNoteHomeBlue,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
        IconButton(onClick = { onAction(HomeAction.CATEGORIES) }) {
            Icon(
                Icons.Filled.Edit,
                contentDescription = stringResource(HomeAction.CATEGORIES.titleRes)
            )
        }
    }
}
