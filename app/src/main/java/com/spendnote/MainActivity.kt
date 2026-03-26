package com.spendnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.spendnote.ui.navigation.SpendNoteNavGraph
import com.spendnote.ui.theme.SpendNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SpendNoteTheme {
                SpendNoteNavGraph()
            }
        }
    }
}
