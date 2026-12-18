package com.example.myflynote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.myflynote.ui.navigation.FlyNoteGraph
import com.example.myflynote.ui.theme.FlyNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlyNoteTheme {
                FlyNoteGraph()
            }
        }
    }
}
