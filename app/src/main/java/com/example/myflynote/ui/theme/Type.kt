package com.example.myflynote.ui.theme

import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

internal val FlyNoteCompanyNameTextStyle = TextStyle(
    color = FlyNoteBlue,
    fontSize = 22.sp,
    fontWeight = FontWeight.Bold,
    fontFamily = FontFamily.SansSerif,
    fontStyle = FontStyle.Italic,
    letterSpacing = 0.01.em,
    textAlign = TextAlign.Center,
    platformStyle = PlatformTextStyle(includeFontPadding = false)
)

