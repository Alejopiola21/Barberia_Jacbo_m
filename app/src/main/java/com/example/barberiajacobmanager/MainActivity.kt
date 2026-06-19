package com.example.barberiajacobmanager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.barberiajacobmanager.theme.BarberiaJacobManagerTheme

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.barberiajacobmanager.data.SettingsManager

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val settingsManager = SettingsManager(this)

    enableEdgeToEdge()
    setContent {
      val isDark by settingsManager.isDarkMode.collectAsState(initial = true)
      
      BarberiaJacobManagerTheme(darkTheme = isDark, dynamicColor = false) { 
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { 
          MainNavigation() 
        } 
      }
    }
  }
}
