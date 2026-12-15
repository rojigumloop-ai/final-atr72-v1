package com.example.abbreviations

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.abbreviations.ui.AbbreviationsApp
import com.example.abbreviations.ui.theme.AbbreviationsTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AbbreviationsTheme {
                AbbreviationsApp()
            }
        }
    }
}
