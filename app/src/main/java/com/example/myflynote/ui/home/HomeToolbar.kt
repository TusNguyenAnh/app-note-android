package com.example.myflynote.ui.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.myflynote.R
import com.example.myflynote.ui.theme.FlyNoteHomeBlue
import com.example.myflynote.ui.theme.FlyNoteHomeNoteBackground

@Composable
internal fun HomeToolbar(onAction: (HomeAction) -> Unit) {
    val toolbarContentColor = MaterialTheme.colorScheme.onPrimary
    Surface(color = FlyNoteHomeBlue, contentColor = toolbarContentColor) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolbarIcon(HomeAction.MENU, rememberVectorPainter(Icons.Filled.Menu), onAction)
            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            ToolbarIcon(HomeAction.SEARCH, rememberVectorPainter(Icons.Filled.Search), onAction)
            ToolbarIcon(HomeAction.SYNC, painterResource(R.drawable.ic_home_cloud_sync), onAction)
            TextButton(
                onClick = { onAction(HomeAction.PRO) },
                contentPadding = PaddingValues(horizontal = 4.dp),
                colors = ButtonDefaults.textButtonColors(contentColor = toolbarContentColor)
            ) {
                Surface(
                    shape = CircleShape,
                    color = FlyNoteHomeNoteBackground,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    Text(
                        text = stringResource(R.string.home_pro),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            ToolbarIcon(HomeAction.OPTIONS, rememberVectorPainter(Icons.Filled.MoreVert), onAction)
        }
    }
}

@Composable
private fun ToolbarIcon(action: HomeAction, painter: Painter, onAction: (HomeAction) -> Unit) {
    IconButton(onClick = { onAction(action) }) {
        Icon(painter = painter, contentDescription = stringResource(action.titleRes))
    }
}
