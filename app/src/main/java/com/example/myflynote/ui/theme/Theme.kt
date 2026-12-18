package com.example.myflynote.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FlyNoteColorScheme = lightColorScheme(
    primary = FlyNotePrimary,
    onPrimary = FlyNoteSurface,
    background = FlyNoteBackground,
    onBackground = FlyNotePrimary,
    surface = FlyNoteSurface,
    onSurface = FlyNotePrimary
)

@Composable
internal fun FlyNoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = FlyNoteColorScheme, content = content)
}
