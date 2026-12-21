package com.example.myflynote.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.myflynote.R

@Composable
internal fun FlyNoteLogo() {
    Image(
        painter = painterResource(R.drawable.ic_flynote),
        contentDescription = null,
        modifier = Modifier.size(100.dp)
    )
}
