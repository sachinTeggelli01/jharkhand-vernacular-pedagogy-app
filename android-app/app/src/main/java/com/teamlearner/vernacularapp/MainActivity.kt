package com.teamlearner.vernacularapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.teamlearner.vernacularapp.navigation.AppNavHost
import com.teamlearner.vernacularapp.ui.theme.NatureStorybookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NatureStorybookTheme {
                AppNavHost()
            }
        }
    }
}
