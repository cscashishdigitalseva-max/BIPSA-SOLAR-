package com.bipsasolar.customer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bipsasolar.customer.data.AppPreferences
import com.bipsasolar.customer.ui.navigation.BipsaRootApp
import com.bipsasolar.customer.ui.theme.AppThemeMode
import com.bipsasolar.customer.ui.theme.BipsaSolarTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val preferences = remember { AppPreferences(applicationContext) }
            val themeMode by preferences.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
            val scope = rememberCoroutineScope()

            BipsaSolarTheme(themeMode = themeMode) {
                BipsaRootApp(
                    preferences = preferences,
                    themeMode = themeMode,
                    onThemeModeChange = { mode ->
                        scope.launch { preferences.setThemeMode(mode) }
                    }
                )
            }
        }
    }
}
