package com.crossfit.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.crossfit.tracker.navigation.AppNavigation
import com.crossfit.tracker.ui.theme.CrossFitTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CrossFitTrackerTheme {
                AppNavigation()
            }
        }
    }
}
